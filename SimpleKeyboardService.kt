package com.example.simplekeyboard

import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

class SimpleKeyboardService : InputMethodService(), View.OnClickListener {

    private var isArabic = true
    private var isShift = false

    private val arabicRows = listOf(
        listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"),
        listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط"),
        listOf("ذ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ", "د"),
        listOf("SHIFT", "AR/EN", "،", "SPACE", "BACK", "ENTER")
    )

    private val englishRows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("SHIFT", "z", "x", "c", "v", "b", "n", "m", "BACK"),
        listOf("AR/EN", "،", "SPACE", "ENTER")
    )

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#222222"))
            setPadding(6, 6, 6, 6)
        }

        val rows = if (isArabic) arabicRows else englishRows

        for (row in rows) {
            val rowView = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            }

            for (key in row) {
                val button = Button(this).apply {
                    text = labelFor(key)
                    tag = key
                    textSize = 16f
                    minWidth = 0
                    minimumWidth = 0
                    setPadding(0, 0, 0, 0)
                    setOnClickListener(this@SimpleKeyboardService)
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        weightFor(key)
                    )
                }
                rowView.addView(button)
            }

            root.addView(rowView)
        }

        return root
    }

    private fun labelFor(key: String): String {
        return when (key) {
            "SHIFT" -> if (isShift) "⇧" else "shift"
            "AR/EN" -> if (isArabic) "EN" else "ع"
            "SPACE" -> "مسافة"
            "BACK" -> "⌫"
            "ENTER" -> "↵"
            else -> {
                if (!isArabic && isShift && key.length == 1) {
                    key.uppercase()
                } else {
                    key
                }
            }
        }
    }

    private fun weightFor(key: String): Float {
        return when (key) {
            "SPACE" -> 4f
            "SHIFT", "BACK", "ENTER", "AR/EN" -> 1.6f
            else -> 1f
        }
    }

    override fun onClick(v: View) {
        val key = v.tag as String

        when (key) {
            "SHIFT" -> {
                isShift = !isShift
                setInputView(onCreateInputView())
            }

            "AR/EN" -> {
                isArabic = !isArabic
                isShift = false
                setInputView(onCreateInputView())
            }

            "SPACE" -> commit(" ")

            "BACK" -> {
                currentInputConnection?.deleteSurroundingText(1, 0)
            }

            "ENTER" -> {
                val ic = currentInputConnection
                val action = currentInputEditorInfo
                    ?.imeOptions
                    ?.and(EditorInfo.IME_MASK_ACTION)
                    ?: 0

                if (ic != null) {
                    if (action != 0 && action != EditorInfo.IME_ACTION_NONE) {
                        ic.performEditorAction(action)
                    } else {
                        ic.commitText("\n", 1)
                    }
                }
            }

            else -> {
                val text = if (!isArabic && isShift && key.length == 1) {
                    key.uppercase()
                } else {
                    key
                }

                commit(text)

                if (isShift && !isArabic) {
                    isShift = false
                    setInputView(onCreateInputView())
                }
            }
        }
    }

    private fun commit(text: String) {
        currentInputConnection?.commitText(text, 1)
    }
}