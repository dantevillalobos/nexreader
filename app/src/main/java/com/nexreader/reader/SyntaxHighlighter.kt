package com.nexreader.reader

import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import java.util.regex.Pattern

object SyntaxHighlighter {

    fun highlight(text: String, fileName: String): SpannableString {
        val spannable = SpannableString(text)
        val ext = fileName.substringAfterLast('.', "").lowercase()

        when (ext) {
            "kt", "kts" -> highlightKotlin(spannable)
            "java" -> highlightJava(spannable)
            "xml", "html", "htm" -> highlightXml(spannable)
            "css" -> highlightCss(spannable)
            "js", "ts", "mjs", "cjs" -> highlightJs(spannable)
            "json", "yaml", "yml", "toml" -> highlightConfig(spannable)
            "py" -> highlightPython(spannable)
            "rs" -> highlightRust(spannable)
            "go" -> highlightGo(spannable)
            "cpp", "c", "h" -> highlightCpp(spannable)
            "sql" -> highlightSql(spannable)
            "md", "markdown" -> highlightMarkdown(spannable)
            "sh", "bash", "zsh", "ps1" -> highlightShell(spannable)
            "gradle", "groovy" -> highlightGroovy(spannable)
            else -> highlightPlainText(spannable)
        }

        return spannable
    }

    private fun apply(text: SpannableString, pattern: String, color: Int) {
        try {
            val m = Pattern.compile(pattern, Pattern.MULTILINE).matcher(text)
            while (m.find()) {
                text.setSpan(ForegroundColorSpan(color), m.start(), m.end(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        } catch (_: Exception) { }
    }

    private fun applySingle(text: SpannableString, pattern: String, color: Int) {
        try {
            val m = Pattern.compile(pattern).matcher(text)
            if (m.find()) {
                text.setSpan(ForegroundColorSpan(color), m.start(), m.end(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        } catch (_: Exception) { }
    }

    private val strCol = Color.parseColor("#00BFA5")
    private val kwCol = Color.parseColor("#2962FF")
    private val cmCol = Color.parseColor("#9E9E9E")
    private val numCol = Color.parseColor("#FF6D00")
    private val annCol = Color.parseColor("#FF6D00")
    private val typCol = Color.parseColor("#0D47A1")
    private val fnCol = Color.parseColor("#00838F")
    private val opCol = Color.parseColor("#E64A19")
    private val hdrCol = Color.parseColor("#2962FF")
    private val lnkCol = Color.parseColor("#00BFA5")

    private fun highlightKotlin(s: SpannableString) {
        apply(s, "\\b(fun|val|var|class|object|interface|enum|data|sealed|open|abstract|override|private|public|protected|internal|if|else|when|for|while|do|return|import|package|try|catch|finally|throw|null|true|false|this|super|in|is|as|typealias|companion|init|constructor)\\b", kwCol)
        apply(s, "\"[^\"]*\"|'[^']*'|\"\"\"[^\"]*\"\"\"", strCol)
        apply(s, "//.*|/\\*[\\s\\S]*?\\*/", cmCol)
        apply(s, "\\b\\d+\\.?\\d*[fFLl]?\\b", numCol)
        apply(s, "@\\w+", annCol)
        apply(s, "\\b(Int|String|Boolean|Float|Double|Long|Short|Byte|Char|Unit|Any|Nothing|List|Map|Set|MutableList|MutableMap|MutableSet|Array)\\b", typCol)
    }

    private fun highlightJava(s: SpannableString) {
        apply(s, "\\b(public|private|protected|static|final|class|interface|enum|extends|implements|if|else|for|while|do|switch|case|break|continue|return|new|try|catch|finally|throw|throws|import|package|void|boolean|int|long|float|double|char|byte|short|null|true|false|this|super|abstract|synchronized|volatile|transient|native|strictfp)\\b", kwCol)
        apply(s, "\"[^\"]*\"|'[^']*'", strCol)
        apply(s, "//.*|/\\*[\\s\\S]*?\\*/", cmCol)
        apply(s, "\\b\\d+\\.?\\d*[fFLl]?\\b", numCol)
        apply(s, "@\\w+", annCol)
    }

    private fun highlightXml(s: SpannableString) {
        apply(s, "&lt;[\\w:/]+|&lt;/[\\w:]+|/&gt;|&lt;[\\s\\S]*?&gt;", kwCol)
        apply(s, "\\w+=\\\"[^\"]*\\\"|\\w+='[^']*'", strCol)
        apply(s, "&lt;!--[\\s\\S]*?--&gt;", cmCol)
    }

    private fun highlightCss(s: SpannableString) {
        apply(s, "\\b[a-z-]+(?=\\s*:)", fnCol)
        apply(s, "[#.][a-zA-Z0-9_-]+", annCol)
        apply(s, "#[0-9a-fA-F]{3,8}|rgba?\\([^)]+\\)|\\b\\d+(\\.\\d+)?(px|em|rem|%|vh|vw)?\\b", numCol)
        apply(s, "\"[^\"]*\"|'[^']*'", strCol)
        apply(s, "/\\*[\\s\\S]*?\\*/", cmCol)
    }

    private fun highlightJs(s: SpannableString) {
        apply(s, "\\b(const|let|var|function|class|import|export|from|return|if|else|for|while|do|switch|case|break|continue|new|try|catch|finally|throw|async|await|yield|null|undefined|true|false|this|typeof|instanceof|in|of)\\b", kwCol)
        apply(s, "\"[^\"]*\"|'[^']*'|`[^`]*`", strCol)
        apply(s, "//.*|/\\*[\\s\\S]*?\\*/", cmCol)
        apply(s, "\\b\\d+\\.?\\d*\\b", numCol)
    }

    private fun highlightPython(s: SpannableString) {
        apply(s, "\\b(def|class|if|elif|else|for|while|try|except|finally|return|yield|import|from|as|with|pass|break|continue|raise|and|or|not|in|is|lambda|True|False|None|self|async|await|global|nonlocal|del|print)\\b", kwCol)
        apply(s, "\"[^\"]*\"|'[^']*'|\"\"\"[\\s\\S]*?\"\"\"|'''[\\s\\S]*?'''", strCol)
        apply(s, "#.*", cmCol)
        apply(s, "\\b\\d+\\.?\\d*\\b", numCol)
        apply(s, "@\\w+", annCol)
    }

    private fun highlightRust(s: SpannableString) {
        apply(s, "\\b(fn|let|mut|const|if|else|for|while|loop|match|return|struct|enum|impl|trait|pub|use|mod|crate|self|super|where|as|in|ref|move|async|await|unsafe|true|false|Some|None|Ok|Err)\\b", kwCol)
        apply(s, "\"[^\"]*\"|'[^']*'", strCol)
        apply(s, "//.*|/\\*[\\s\\S]*?\\*/", cmCol)
        apply(s, "\\b\\d+\\.?\\d*[iuf]?\\d*\\b", numCol)
    }

    private fun highlightGo(s: SpannableString) {
        apply(s, "\\b(func|package|import|return|if|else|for|range|switch|case|break|continue|go|defer|select|chan|struct|interface|map|type|var|const|nil|true|false|make|new|len|cap|append|error|string|int|bool|float64|byte|rune)\\b", kwCol)
        apply(s, "\"[^\"]*\"|`[^`]*`", strCol)
        apply(s, "//.*|/\\*[\\s\\S]*?\\*/", cmCol)
        apply(s, "\\b\\d+\\.?\\d*\\b", numCol)
    }

    private fun highlightCpp(s: SpannableString) {
        apply(s, "\\b(int|void|char|float|double|bool|long|short|unsigned|signed|struct|class|enum|union|if|else|for|while|do|switch|case|break|continue|return|new|delete|try|catch|throw|namespace|using|include|template|typename|virtual|override|const|static|public|private|protected|true|false|nullptr)\\b", kwCol)
        apply(s, "\"[^\"]*\"|'[^']*'", strCol)
        apply(s, "//.*|/\\*[\\s\\S]*?\\*/", cmCol)
        apply(s, "#include.*|#define.*|#ifdef.*|#ifndef.*|#endif.*|#pragma.*|#if.*", annCol)
        apply(s, "\\b\\d+\\.?\\d*[fF]?[lL]?\\b", numCol)
    }

    private fun highlightSql(s: SpannableString) {
        apply(s, "\\b(SELECT|FROM|WHERE|INSERT|INTO|VALUES|UPDATE|SET|DELETE|CREATE|TABLE|DROP|ALTER|ADD|COLUMN|INDEX|VIEW|JOIN|LEFT|RIGHT|INNER|OUTER|ON|AND|OR|NOT|IN|LIKE|BETWEEN|IS|NULL|AS|ORDER|BY|GROUP|HAVING|LIMIT|OFFSET|UNION|ALL|DISTINCT|COUNT|SUM|AVG|MIN|MAX|EXISTS|CASE|WHEN|THEN|ELSE|END|PRIMARY|KEY|FOREIGN|REFERENCES|CASCADE|INTEGER|VARCHAR|TEXT|BOOLEAN|DATE|TIMESTAMP|FLOAT)\\b", kwCol)
        apply(s, "'[^']*'", strCol)
        apply(s, "--.*|/\\*[\\s\\S]*?\\*/", cmCol)
        apply(s, "\\b\\d+\\.?\\d*\\b", numCol)
    }

    private fun highlightMarkdown(s: SpannableString) {
        apply(s, "^#{1,6}\\s.*$", hdrCol)
        apply(s, "\\[([^]]+)\\]\\(([^)]+)\\)", lnkCol)
        apply(s, "\\*\\*[^*]+\\*\\*|\\*[^*]+\\*|__[^_]+__|_[^_]+_", opCol)
        apply(s, "`[^`]+`", strCol)
        apply(s, "^-{3,}|^\\*{3,}", cmCol)
        apply(s, "^-\\s.*|^\\*\\s.*|^\\d+\\.\\s.*", numCol)
    }

    private fun highlightShell(s: SpannableString) {
        apply(s, "\\b(if|then|else|elif|fi|for|while|do|done|case|esac|function|return|exit|break|continue|in|select|until|declare|local|export|readonly|unset|set|shopt|trap)\\b", kwCol)
        apply(s, "\"[^\"]*\"|'[^']*'", strCol)
        apply(s, "#.*", cmCol)
        apply(s, "\\b\\d+\\.?\\d*\\b", numCol)
    }

    private fun highlightGroovy(s: SpannableString) {
        apply(s, "\\b(def|class|interface|enum|trait|if|else|for|while|do|switch|case|break|continue|return|try|catch|finally|throw|import|package|new|null|true|false|this|super|in|as|it|abstract|static|public|private|protected|final|void|boolean|int|long|float|double|char|byte|short|String|List|Map|Set)\\b", kwCol)
        apply(s, "\"[^\"]*\"|'[^']*'|/[^/]*/", strCol)
        apply(s, "//.*|/\\*[\\s\\S]*?\\*/", cmCol)
        apply(s, "\\b\\d+\\.?\\d*\\b", numCol)
        apply(s, "@\\w+", annCol)
    }

    private fun highlightConfig(s: SpannableString) {
        apply(s, "\"[^\"]*\"", strCol)
        apply(s, "\\b(true|false|null)\\b", kwCol)
        apply(s, "\\b\\d+\\.?\\d*[eE]?[+-]?\\d*\\b", numCol)
        apply(s, "#.*|//.*", cmCol)
    }

    private fun highlightPlainText(s: SpannableString) {
        // No specific highlighting
    }
}
