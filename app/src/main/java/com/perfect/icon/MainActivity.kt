package com.perfect.icon

import android.app.Activity
import android.content.res.XmlResourceParser
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.TextView
import org.xmlpull.v1.XmlPullParser

class MainActivity : Activity() {

    private data class PackIcon(val name: String, val label: String, val resId: Int)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val root = findViewById<View>(R.id.root)
        applySystemBarInsets(root)

        val icons = loadIcons()
        findViewById<TextView>(R.id.iconCount).text = getString(R.string.icon_count, icons.size)
        findViewById<GridView>(R.id.iconGrid).adapter = IconAdapter(icons)
    }

    private fun applySystemBarInsets(root: View) {
        root.setOnApplyWindowInsetsListener { view, insets ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val bars = insets.getInsets(
                    WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
                )
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            } else {
                @Suppress("DEPRECATION")
                view.setPadding(
                    insets.systemWindowInsetLeft,
                    insets.systemWindowInsetTop,
                    insets.systemWindowInsetRight,
                    insets.systemWindowInsetBottom
                )
            }
            insets
        }
        root.requestApplyInsets()
    }

    private fun loadIcons(): List<PackIcon> {
        val icons = mutableListOf<PackIcon>()
        val parser: XmlResourceParser = resources.getXml(R.xml.drawable)
        try {
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name == "item") {
                    val name = parser.getAttributeValue(null, "drawable")
                    if (!name.isNullOrBlank()) {
                        val resId = resources.getIdentifier(name, "drawable", packageName)
                            .takeIf { it != 0 }
                            ?: resources.getIdentifier(name, "mipmap", packageName)
                        if (resId != 0) {
                            icons.add(PackIcon(name, displayName(name), resId))
                        }
                    }
                }
                event = parser.next()
            }
        } finally {
            parser.close()
        }
        return icons
    }

    private fun displayName(name: String): String {
        return name.split('_').joinToString(" ") { part ->
            part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
    }

    private inner class IconAdapter(private val icons: List<PackIcon>) : BaseAdapter() {
        override fun getCount(): Int = icons.size

        override fun getItem(position: Int): PackIcon = icons[position]

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: LayoutInflater.from(parent.context)
                .inflate(R.layout.item_icon, parent, false)
            val packIcon = icons[position]
            val image = view.findViewById<ImageView>(R.id.icon)
            image.setImageResource(packIcon.resId)
            image.contentDescription = packIcon.label
            view.findViewById<TextView>(R.id.iconName).text = packIcon.label
            return view
        }
    }
}
