package com.example.socialspace

import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.text.InputFilter
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.ViewModelProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.socialspace.SocialViewModel.Screen

class MainActivity : ComponentActivity() {
    private lateinit var vm: SocialViewModel
    private val bg = Color.parseColor("#F5F6FA")
    private val ink = Color.parseColor("#20243A")
    private val muted = Color.parseColor("#666B80")
    private val accent = Color.parseColor("#4F46E5")
    private val pale = Color.parseColor("#E8E7FF")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vm = ViewModelProvider(this)[SocialViewModel::class.java]
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (vm.screen == Screen.FEED) finish()
                else navigate(if (vm.screen == Screen.EDIT) Screen.PROFILE else Screen.FEED)
            }
        })
        render()
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density + .5f).toInt()
    private fun rounded(color: Int, radius: Int = 16): GradientDrawable = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun row() = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    private fun label(value: String, size: Float = 16f, color: Int = ink, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color); if (bold) setTypeface(null, Typeface.BOLD)
    }
    private fun LinearLayout.space(h: Int) { addView(View(this@MainActivity), LinearLayout.LayoutParams(1, dp(h))) }
    private fun LinearLayout.full(v: View, height: Int = -2) { addView(v, LinearLayout.LayoutParams(-1, if (height < 0) height else dp(height))) }
    private fun button(value: String, primary: Boolean = true, click: () -> Unit) = Button(this).apply {
        text = value; isAllCaps = false; textSize = 15f; minHeight = dp(48); minimumHeight = dp(48)
        setTextColor(if (primary) Color.WHITE else accent); background = rounded(if (primary) accent else pale, 12)
        setOnClickListener { click() }
    }
    private fun navigate(screen: Screen) { hideKeyboard(); vm.screen = screen; render() }
    private fun hideKeyboard() { currentFocus?.let { (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(it.windowToken, 0); it.clearFocus() } }
    private fun action(block: () -> Unit) {
        try { block(); hideKeyboard(); render() }
        catch (e: IllegalArgumentException) { Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show() }
    }
    private fun render() {
        val root = column().apply { setBackgroundColor(bg); isFocusableInTouchMode = true }
        val header = column().apply { setPadding(dp(20), dp(18), dp(20), dp(12)); full(label("SocialSpace", 26f, accent, true)); space(4)
            full(label(when(vm.screen) { Screen.FEED -> "Стрічка"; Screen.CREATE -> "Нова публікація"; Screen.PROFILE -> "Мій профіль"; Screen.EDIT -> "Редагування профілю" }, 20f, ink, true)) }
        root.full(header)
        val scroll = ScrollView(this).apply { isFillViewport = true }
        val body = column().apply { setPadding(dp(20), dp(8), dp(20), dp(20)) }
        scroll.addView(body); root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        when(vm.screen) { Screen.FEED -> feed(body); Screen.CREATE -> create(body); Screen.PROFILE -> profile(body); Screen.EDIT -> edit(body) }
        val nav = row().apply { setPadding(dp(10), dp(8), dp(10), dp(8)); setBackgroundColor(Color.WHITE) }
        listOf("Стрічка" to Screen.FEED, "Створити" to Screen.CREATE, "Профіль" to Screen.PROFILE).forEach { (title, screen) ->
            val selected = vm.screen == screen || (vm.screen == Screen.EDIT && screen == Screen.PROFILE)
            val item = button(title, selected) { navigate(screen) }
            nav.addView(item, LinearLayout.LayoutParams(0, dp(48), 1f).apply { setMargins(dp(4), 0, dp(4), 0) })
        }
        root.full(nav); setContentView(root); root.requestFocus()
    }
    private fun card() = column().apply { background = rounded(Color.WHITE); setPadding(dp(16), dp(16), dp(16), dp(16)) }
    private fun feed(body: LinearLayout) {
        val items = vm.feed()
        if (items.isEmpty()) body.full(label("Публікацій поки немає", 16f, muted))
        items.forEach { item ->
            val c = card(); c.full(label(item.author.displayName, 17f, ink, true)); c.space(3)
            c.full(label(SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(item.post.createdAt)), 12f, muted)); c.space(12)
            c.full(label(item.post.content)); c.space(12)
            c.full(button(if(item.likedByMe) "♥  ${item.likeCount}  Подобається" else "♡  ${item.likeCount}  Подобається", false) { vm.toggleLike(item.post.id); render() }, 48)
            body.full(c); body.space(12)
        }
    }
    private fun field(value: String, hintText: String, max: Int, lines: Int, change: (String) -> Unit) = EditText(this).apply {
        setText(value); hint = hintText; setTextColor(ink); setHintTextColor(muted); textSize = 16f
        background = rounded(Color.WHITE, 12); setPadding(dp(14), dp(12), dp(14), dp(12)); filters = arrayOf(InputFilter.LengthFilter(max))
        inputType = android.text.InputType.TYPE_CLASS_TEXT or (if (lines > 1) android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE else android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)
        setSingleLine(lines == 1); minLines = lines; gravity = Gravity.TOP or Gravity.START
        addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { change(s.toString()) }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
    private fun create(body: LinearLayout) {
        body.full(label("Текст публікації", 16f, ink, true)); body.space(8)
        val count = label("${vm.draft.length}/500", 13f, muted).apply { gravity = Gravity.END }
        body.full(field(vm.draft, "Про що ви думаєте?", ModelRules.MAX_POST, 6) { vm.draft = it; count.text = "${it.length}/500" }); body.space(6)
        body.full(count); body.space(16); body.full(button("Опублікувати") { action { vm.publish() } }, 48)
    }
    private fun profile(body: LinearLayout) {
        val u = vm.profile(); val c = card(); val avatar = label(u.displayName.take(1).uppercase(), 32f, accent, true).apply { gravity = Gravity.CENTER; background = rounded(pale, 36) }
        c.addView(avatar, LinearLayout.LayoutParams(dp(72), dp(72)).apply { gravity = Gravity.CENTER_HORIZONTAL }); c.space(12)
        c.full(label(u.displayName, 22f, ink, true).apply { gravity = Gravity.CENTER }); c.space(6)
        c.full(label(u.bio.ifBlank { "Опис відсутній" }, 16f, muted).apply { gravity = Gravity.CENTER }); c.space(16)
        c.full(button("Редагувати профіль") { vm.startEdit(); render() }, 48); body.full(c); body.space(16)
        body.full(label("Мої публікації: ${vm.feed().count { it.post.authorId == u.id }}", 16f, ink, true))
    }
    private fun edit(body: LinearLayout) {
        body.full(label("Ім’я", 16f, ink, true)); body.space(8)
        body.full(field(vm.editName, "Ім’я", ModelRules.MAX_NAME, 1) { vm.editName = it }); body.space(16)
        body.full(label("Про себе", 16f, ink, true)); body.space(8)
        body.full(field(vm.editBio, "Короткий опис", ModelRules.MAX_BIO, 4) { vm.editBio = it }); body.space(16)
        body.full(button("Зберегти") { action { vm.saveProfile() } }, 48); body.space(8)
        body.full(button("Скасувати", false) { navigate(Screen.PROFILE) }, 48)
    }
}
