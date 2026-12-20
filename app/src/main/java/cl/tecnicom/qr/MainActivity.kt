package cl.tecnicom.qr

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.ComponentActivity
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.MultiFormatWriter
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import java.io.OutputStream

class MainActivity : ComponentActivity() {
 private lateinit var root: LinearLayout
 private var generated: Bitmap? = null
 private val scan = registerForActivityResult(ScanContract()) { result ->
  result.contents?.let { showResult(it, result.formatName ?: "Código") }
 }
 private val gallery = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
  if (uri != null) try {
   val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
   val scaled = if (bitmap.width > 1600 || bitmap.height > 1600) Bitmap.createScaledBitmap(bitmap, (bitmap.width * (1600f / maxOf(bitmap.width, bitmap.height))).toInt(), (bitmap.height * (1600f / maxOf(bitmap.width, bitmap.height))).toInt(), true) else bitmap
   val pixels = IntArray(scaled.width * scaled.height)
   scaled.getPixels(pixels, 0, scaled.width, 0, 0, scaled.width, scaled.height)
   val source = RGBLuminanceSource(scaled.width, scaled.height, pixels)
   val decoded = MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(source)))
   showResult(decoded.text, decoded.barcodeFormat.toString())
  } catch (e: Exception) { toast("No se detectó un código legible") }
 }
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); home() }
 private fun layout(title: String) {
  root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 30, 28, 20) }
  val scroll = ScrollView(this); scroll.addView(root); setContentView(scroll)
  root.addView(TextView(this).apply { text = title; textSize = 26f; setTextColor(Color.rgb(24,43,69)); gravity = Gravity.CENTER; setPadding(0,10,0,28) })
 }
 private fun button(text: String, action: () -> Unit) { root.addView(Button(this).apply { this.text = text; setOnClickListener { action() } }) }
 private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()
 private fun home() {
  layout("Tecnicom QR")
  button("Escanear con cámara") { scan.launch(ScanOptions().setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES).setPrompt("Enfoca el código QR o de barras").setBeepEnabled(false).setOrientationLocked(false)) }
  button("Leer imagen de galería") { gallery.launch("image/*") }
  button("Crear QR o código de barras") { generateScreen() }
  button("Historial local") { history() }
  root.addView(TextView(this).apply { text = "Sin anuncios · Sin cuentas · Funciona offline"; gravity = Gravity.CENTER; setPadding(0,30,0,0) })
 }
 private fun showResult(value: String, format: String) {
  saveHistory("LEÍDO", format, value)
  AlertDialog.Builder(this).setTitle("$format detectado").setMessage(value)
   .setPositiveButton("Copiar") { _, _ -> val clip = android.content.ClipData.newPlainText("Código", value); (getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager).setPrimaryClip(clip); toast("Copiado") }
   .setNeutralButton("Compartir") { _, _ -> startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, value) }, "Compartir")) }
   .setNegativeButton("Cerrar", null).show()
 }
 private fun generateScreen() {
  layout("Crear código")
  val input = EditText(this).apply { hint = "URL, texto o número"; inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE; minLines = 2 }
  root.addView(input)
  val formats = arrayOf("QR", "CODE_128", "EAN_13", "EAN_8", "UPC_A", "CODE_39", "ITF", "PDF_417", "DATA_MATRIX", "AZTEC")
  val selector = Spinner(this); selector.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, formats); root.addView(selector)
  button("Generar") {
   val value = input.text.toString().trim(); if (value.isBlank()) { toast("Ingresa un contenido"); return@button }
   val fmt = BarcodeFormat.valueOf(if (selector.selectedItem == "QR") "QR_CODE" else selector.selectedItem.toString())
   try {
    val matrix = MultiFormatWriter().encode(value, fmt, if (fmt == BarcodeFormat.QR_CODE) 640 else 900, if (fmt == BarcodeFormat.QR_CODE) 640 else 360)
    val pixels = IntArray(matrix.width * matrix.height) { i -> if (matrix[i % matrix.width, i / matrix.width]) Color.BLACK else Color.WHITE }
    val bmp = Bitmap.createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
    bmp.setPixels(pixels, 0, matrix.width, 0, 0, matrix.width, matrix.height)
    generated = bmp
    saveHistory("CREADO", fmt.toString(), value)
    val image = ImageView(this).apply { setImageBitmap(bmp); adjustViewBounds = true }
    root.addView(image, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    button("Guardar PNG") { saveImage(bmp) }
   } catch (e: Exception) { toast("Datos no válidos para este formato: ${e.message}") }
  }
  button("Volver") { home() }
 }
 private fun saveImage(bitmap: Bitmap) {
  try {
   val values = android.content.ContentValues().apply { put(MediaStore.Images.Media.DISPLAY_NAME, "tecnicom-qr-${System.currentTimeMillis()}.png"); put(MediaStore.Images.Media.MIME_TYPE, "image/png"); put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/TecnicomQR") }
   val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: error("No se pudo crear imagen")
   contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } ?: error("No se pudo escribir imagen")
   toast("PNG guardado en Imágenes/TecnicomQR")
  } catch (e: Exception) { toast("Error al guardar: ${e.message}") }
 }
 private fun saveHistory(kind: String, format: String, value: String) {
  val prefs = getSharedPreferences("history", MODE_PRIVATE)
  val existing = prefs.getString("entries", "") ?: ""
  val entry = listOf(System.currentTimeMillis().toString(), kind, format, value).joinToString("|") { android.util.Base64.encodeToString(it.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP) }
  prefs.edit().putString("entries", (entry + "\n" + existing).lineSequence().take(200).joinToString("\n")).apply()
 }
 private fun history() {
  layout("Historial")
  val entries = getSharedPreferences("history", MODE_PRIVATE).getString("entries", "") ?: ""
  if (entries.isBlank()) root.addView(TextView(this).apply { text = "Sin registros" })
  entries.lineSequence().filter { it.isNotBlank() }.forEach { line ->
   try { val fields = line.split("|").map { String(android.util.Base64.decode(it, android.util.Base64.NO_WRAP), Charsets.UTF_8) }; if (fields.size == 4) button("${fields[1]} · ${fields[2]} · ${fields[3].take(50)}") { showResult(fields[3], fields[2]) } } catch (_: Exception) {}
  }
  button("Borrar historial") { AlertDialog.Builder(this).setMessage("¿Eliminar todo el historial?").setPositiveButton("Eliminar") { _, _ -> getSharedPreferences("history", MODE_PRIVATE).edit().clear().apply(); history() }.setNegativeButton("Cancelar", null).show() }
  button("Volver") { home() }
 }
}
