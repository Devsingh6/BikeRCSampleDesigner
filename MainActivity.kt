package com.example.bikercsample

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.content.ContentValues
import android.os.Build
import android.provider.MediaStore
import android.view.View
import android.view.Gravity
import android.widget.*
import android.text.Editable
import android.text.TextWatcher
import java.io.OutputStream

class MainActivity : Activity() {
    private val fields = linkedMapOf(
        "Registration number" to "TN 00 AB 1234",
        "Owner name" to "SAMPLE OWNER",
        "Registration date" to "01-Jan-2025",
        "RC validity" to "01-Jan-2040",
        "Vehicle class" to "MOTORCYCLE",
        "Fuel type" to "PETROL",
        "Manufacturer" to "SAMPLE MOTORS",
        "Model" to "CITY BIKE 150",
        "Vehicle colour" to "BLACK",
        "Cubic capacity (CC)" to "150",
        "Chassis number (masked)" to "XXXXXX123456",
        "Engine number (masked)" to "XXXXXX654321",
        "Issuing state" to "TAMIL NADU",
        "Seating capacity" to "2"
    )
    private val inputs = linkedMapOf<String, EditText>()
    private lateinit var preview: CardPreview
    private var side = CardSide.FRONT

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(20, 43, 74)
        window.navigationBarColor = Color.rgb(20, 43, 74)

        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(28))
            setBackgroundColor(Color.rgb(243, 246, 250))
        }
        scroll.addView(page)
        setContentView(scroll)

        page.addView(text("Bike RC Sample Designer", 23f, true, Color.rgb(20,43,74)))
        page.addView(text("Offline sample-card maker · Front and back", 13f, false, Color.DKGRAY))
        page.addView(space(12))

        preview = CardPreview(this) { fields.toMap() }
        page.addView(preview, LinearLayout.LayoutParams(-1, dp(230)))
        page.addView(space(10))

        val sideRow = row()
        sideRow.addView(button("Front preview") { preview.side = CardSide.FRONT; preview.invalidate() })
        sideRow.addView(button("Back preview") { preview.side = CardSide.BACK; preview.invalidate() })
        page.addView(sideRow)

        page.addView(space(12))
        page.addView(text("Vehicle details", 18f, true, Color.rgb(20,43,74)))
        fields.forEach { (label, value) ->
            val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            box.addView(text(label, 12f, true, Color.rgb(83,101,121)))
            val edit = EditText(this).apply {
                setText(value)
                textSize = 14f
                isSingleLine = true
                setPadding(dp(10), dp(7), dp(10), dp(7))
                background = rounded(Color.WHITE, Color.rgb(203,214,224))
            }
            edit.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    fields[label] = s?.toString().orEmpty()
                    preview.invalidate()
                }
                override fun afterTextChanged(s: Editable?) {}
            })
            inputs[label] = edit
            box.addView(edit)
            page.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        }

        page.addView(space(8))
        page.addView(text("Export", 18f, true, Color.rgb(20,43,74)))
        page.addView(button("Download front PNG") { exportPng(CardSide.FRONT) })
        page.addView(button("Download back PNG") { exportPng(CardSide.BACK) })
        page.addView(button("Export both sides as PDF") { exportPdf() })
        page.addView(space(8))
        val note = text(
            "SAMPLE ONLY · NOT VALID. This app creates a non-official design mockup. " +
            "The QR area is decorative and not scannable. Use fictional or masked details only.",
            12f, false, Color.rgb(119,85,28)
        )
        note.setPadding(dp(12), dp(12), dp(12), dp(12))
        note.background = rounded(Color.rgb(255,247,232), Color.rgb(240,215,168))
        page.addView(note)
    }

    private fun exportPng(which: CardSide) {
        val bitmap = renderCard(which)
        val name = "Bike-RC-SAMPLE-${which.name.lowercase()}.png"
        saveMedia(name, "image/png") { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
        toast("$name saved")
    }

    private fun exportPdf() {
        val doc = android.graphics.pdf.PdfDocument()
        listOf(CardSide.FRONT, CardSide.BACK).forEachIndexed { index, which ->
            val info = android.graphics.pdf.PdfDocument.PageInfo.Builder(243, 153, index + 1).create()
            val page = doc.startPage(info)
            val bmp = renderCard(which)
            page.canvas.drawBitmap(bmp, null, RectF(0f, 0f, 243f, 153f), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            doc.finishPage(page)
        }
        val name = "Bike-RC-SAMPLE-front-back.pdf"
        saveMedia(name, "application/pdf") { out -> doc.writeTo(out) }
        doc.close()
        toast("$name saved")
    }

    private fun saveMedia(name: String, mime: String, writer: (OutputStream) -> Unit) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                    put(MediaStore.MediaColumns.MIME_TYPE, mime)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, if (mime == "application/pdf") "Documents/BikeRCSampleDesigner" else "Pictures/BikeRCSampleDesigner")
                }
                val collection = if (mime == "application/pdf") MediaStore.Files.getContentUri("external") else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                val uri = contentResolver.insert(collection, values) ?: throw IllegalStateException("Could not create output file")
                contentResolver.openOutputStream(uri)?.use(writer) ?: throw IllegalStateException("Could not open output file")
            } else {
                val folder = getExternalFilesDir(if (mime == "application/pdf") "Documents" else "Pictures")!!
                folder.mkdirs()
                java.io.File(folder, name).outputStream().use(writer)
            }
        } catch (e: Exception) {
            toast("Export failed: ${e.message}")
        }
    }

    private fun renderCard(which: CardSide): Bitmap {
        val bitmap = Bitmap.createBitmap(856, 540, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        CardPainter.draw(canvas, which, fields)
        return bitmap
    }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 14f
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
            setMargins(dp(3), dp(3), dp(3), dp(3))
        }
    }

    private fun row() = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    private fun text(value: String, size: Float, bold: Boolean, color: Int) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color)
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        setPadding(0, dp(3), 0, dp(3))
    }
    private fun space(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(h)) }
    private fun rounded(fill: Int, stroke: Int) = GradientDrawable().apply {
        setColor(fill); cornerRadius = dp(8).toFloat(); setStroke(dp(1), stroke)
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
}

private enum class CardSide { FRONT, BACK }

private class CardPreview(context: android.content.Context, val data: () -> Map<String, String>) : View(context) {
    var side = CardSide.FRONT
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        CardPainter.draw(canvas, if (side == CardSide.FRONT) CardSide.FRONT else CardSide.BACK, data())
    }
}

private object CardPainter {
    private val navy = Color.rgb(24, 59, 93)
    private val red = Color.rgb(176, 45, 50)
    private val muted = Color.rgb(103, 121, 139)
    private fun paint(color: Int, size: Float = 16f, bold: Boolean = false) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color; textSize = size
        typeface = if (bold) Typeface.create("sans-serif", Typeface.BOLD) else Typeface.create("sans-serif", Typeface.NORMAL)
    }
    fun draw(canvas: Canvas, side: CardSide, d: Map<String, String>) {
        val save = canvas.save()
        canvas.scale(canvas.width / 856f, canvas.height / 540f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = Color.rgb(247, 249, 252); canvas.drawRoundRect(0f, 0f, 856f, 540f, 22f, 22f, p)
        p.color = Color.rgb(28, 110, 168); canvas.drawRoundRect(0f, 0f, 12f, 540f, 5f, 5f, p)
        p.style = Paint.Style.STROKE; p.strokeWidth = 2f; p.color = Color.rgb(174,189,202)
        canvas.drawRoundRect(1f,1f,855f,539f,22f,22f,p); p.style = Paint.Style.FILL
        canvas.drawText(if (side == CardSide.FRONT) "VEHICLE DETAILS CARD" else "VEHICLE INFORMATION", 45f, 62f, paint(navy, 23f, true))
        canvas.drawText("PERSONAL DESIGN MOCKUP · TWO-WHEELER",45f,84f,paint(muted,12f))
        p.color = Color.rgb(213,224,233); canvas.drawRect(45f,100f,810f,102f,p)
        val stamp = paint(red,15f,true); canvas.drawText("SAMPLE ONLY",690f,65f,stamp)
        if (side == CardSide.FRONT) {
            canvas.drawText(d["Registration number"].orEmpty(),45f,155f,paint(Color.rgb(18,62,101),34f,true))
            val rows = listOf(
                "OWNER NAME" to d["Owner name"].orEmpty(),
                "REGISTRATION DATE" to d["Registration date"].orEmpty(),
                "VEHICLE CLASS" to d["Vehicle class"].orEmpty(),
                "FUEL TYPE" to d["Fuel type"].orEmpty(),
                "RC VALIDITY (SAMPLE)" to d["RC validity"].orEmpty(),
                "ISSUING STATE (SAMPLE)" to d["Issuing state"].orEmpty()
            )
            rows.forEachIndexed { i, pair ->
                val x = if (i % 2 == 0) 45f else 445f
                val y = 210f + (i / 2) * 88f
                canvas.drawText(pair.first, x, y, paint(muted,11f,true))
                canvas.drawText(pair.second.take(35), x, y+27f, paint(Color.rgb(23,37,54),18f,true))
            }
        } else {
            val rows = listOf(
                "MANUFACTURER" to d["Manufacturer"].orEmpty(),
                "MODEL" to d["Model"].orEmpty(),
                "VEHICLE COLOUR" to d["Vehicle colour"].orEmpty(),
                "CUBIC CAPACITY" to (d["Cubic capacity (CC)"].orEmpty() + " CC"),
                "CHASSIS (MASKED SAMPLE)" to d["Chassis number (masked)"].orEmpty(),
                "ENGINE (MASKED SAMPLE)" to d["Engine number (masked)"].orEmpty(),
                "SEATING CAPACITY" to d["Seating capacity"].orEmpty()
            )
            rows.forEachIndexed { i, pair ->
                val y = 145f + i * 48f
                canvas.drawText(pair.first,45f,y,paint(muted,10f,true))
                canvas.drawText(pair.second.take(42),45f,y+21f,paint(Color.rgb(23,37,54),16f,true))
            }
            p.color = Color.rgb(236,241,246); canvas.drawRect(640f,170f,790f,320f,p)
            p.style = Paint.Style.STROKE; p.strokeWidth = 3f; p.pathEffect = android.graphics.DashPathEffect(floatArrayOf(10f,7f),0f)
            p.color = muted; canvas.drawRect(640f,170f,790f,320f,p); p.pathEffect = null; p.style = Paint.Style.FILL
            canvas.drawText("DECORATIVE QR",652f,230f,paint(muted,15f,true))
            canvas.drawText("NOT SCANNABLE",657f,253f,paint(muted,12f,true))
        }
        val wm = paint(Color.argb(28,176,45,50),62f,true)
        canvas.save(); canvas.rotate(-18f,430f,330f); canvas.drawText("SAMPLE · NOT VALID",150f,350f,wm); canvas.restore()
        p.color = Color.rgb(213,224,233); canvas.drawRect(45f,475f,810f,477f,p)
        canvas.drawText("NON-OFFICIAL DESIGN MOCKUP",45f,505f,paint(muted,12f,true))
        canvas.drawText("NOT VALID FOR IDENTIFICATION",590f,505f,paint(muted,12f,true))
        canvas.restoreToCount(save)
    }
}
