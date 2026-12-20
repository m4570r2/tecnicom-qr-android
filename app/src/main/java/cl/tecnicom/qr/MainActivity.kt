package cl.tecnicom.qr

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.google.zxing.ResultPoint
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
 private lateinit var shell: LinearLayout
 private var scanner: DecoratedBarcodeView? = null
 private var currentTab = 0
 private var lastScan = ""
 private var lastScanAt = 0L
 private val accent: Int get() = if (Build.VERSION.SDK_INT >= 31) getColor(android.R.color.system_accent1_500) else Color.rgb(48, 112, 174)
 private val surface: Int get() = if (isDark()) Color.rgb(24, 26, 30) else Color.WHITE
 private val foreground: Int get() = if (isDark()) Color.WHITE else Color.rgb(30, 34, 41)
 private fun isDark() = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
 private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
 private fun label(value: String, size: Float = 15f) = TextView(this).apply { text = value; textSize = size; setTextColor(this@MainActivity.foreground); gravity = Gravity.CENTER }
 private fun navButton(icon: String, name: String, selected: Boolean, action: () -> Unit): LinearLayout {
  val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(2, dp(9), 2, dp(8)); setOnClickListener { action() } }
  box.addView(label(icon, 25f)); box.addView(label(name, 12f))
  if (selected) box.setBackgroundColor(if (isDark()) Color.rgb(47, 54, 62) else Color.rgb(232, 238, 245))
  return box
 }
 private fun showTab(tab: Int) {
  scanner?.pause(); scanner = null; currentTab = tab
  shell = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(surface) }
  val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setBackgroundColor(surface) }
  listOf("▣" to "Escanear", "✎" to "Crear", "◷" to "Historial", "⚙" to "Configuración").forEachIndexed { i, pair ->
   nav.addView(navButton(pair.first, pair.second, i == tab) { showTab(i) }, LinearLayout.LayoutParams(0, dp(76), 1f))
  }
  shell.addView(nav)
  val line = View(this).apply { setBackgroundColor(accent) }
  shell.addView(line, LinearLayout.LayoutParams(-1, dp(2)))
  setContentView(shell)
  when(tab) { 0 -> scannerScreen(); 1 -> generateScreen(); 2 -> history(); else -> settingsScreen() }
 }
 private fun scannerScreen() {
  val frame = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
  shell.addView(frame, LinearLayout.LayoutParams(-1, 0, 1f))
  if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
   val btn = Button(this).apply { text = "Permitir cámara"; setOnClickListener { requestPermissions(arrayOf(Manifest.permission.CAMERA), 301) } }
   frame.addView(btn, FrameLayout.LayoutParams(-1, dp(60), Gravity.CENTER)); return
  }
  val view = DecoratedBarcodeView(this)
  scanner = view
  frame.addView(view, FrameLayout.LayoutParams(-1, -1))
  view.decodeContinuous(object: BarcodeCallback {
   override fun barcodeResult(result: BarcodeResult?) {
    val value = result?.text ?: return
    if (value == lastScan && System.currentTimeMillis() - lastScanAt < 2500) return
    lastScan = value; lastScanAt = System.currentTimeMillis()
    view.pause()
    showResult(value, result.barcodeFormat?.toString() ?: "Código")
   }
   override fun possibleResultPoints(resultPoints: MutableList<ResultPoint>?) {}
  })
  view.resume()
  val tools = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(dp(5), dp(8), dp(5), dp(8)); setBackgroundColor(0x99000000.toInt()) }
  fun tool(name: String, action: () -> Unit) {
   tools.addView(Button(this).apply { text = name; textSize = 12f; setAllCaps(false); setOnClickListener { action() } }, LinearLayout.LayoutParams(0, dp(54), 1f))
  }
  var torch = false
  tool("☀ Luz") { torch = !torch; if (torch) view.setTorchOn() else view.setTorchOff() }
  tool("▧ Imagen") { gallery.launch("image/*") }
  tool("? Ayuda") { AlertDialog.Builder(this).setTitle("Escanear códigos").setMessage("Coloca el código dentro del recuadro. Usa Luz si hay poca iluminación o Imagen para leer desde la galería.").setPositiveButton("Entendido",null).show() }
  frame.addView(tools, FrameLayout.LayoutParams(-1, dp(72), Gravity.TOP))
  val footer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(12), dp(12), dp(18)); setBackgroundColor(0xAA000000.toInt()) }
  footer.addView(TextView(this).apply { text = "Enfoca un QR o código de barras"; gravity = Gravity.CENTER; setTextColor(Color.WHITE); textSize = 14f })
  frame.addView(footer, FrameLayout.LayoutParams(-1, dp(66), Gravity.BOTTOM))
 }
 override fun onResume() { super.onResume(); if (currentTab == 0) scanner?.resume() }
 override fun onPause() { scanner?.pause(); super.onPause() }
 override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
  super.onRequestPermissionsResult(requestCode, permissions, grantResults)
  if (requestCode == 301) showTab(0)
 }
 private fun settingsScreen() {
  layout("Configuración")
  root.addView(label("Tecnicom QR · Sin publicidad", 19f))
  root.addView(label("Colores adaptados al sistema Android. Sin cuentas, sin rastreadores publicitarios y con historial local."))
  button("Borrar historial") { AlertDialog.Builder(this).setTitle("Borrar historial").setMessage("Esta acción no se puede deshacer.").setPositiveButton("Eliminar") { _, _ -> getSharedPreferences("history", MODE_PRIVATE).edit().clear().apply(); toast("Historial eliminado") }.setNegativeButton("Cancelar",null).show() }
 }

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
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); window.statusBarColor = surface; window.navigationBarColor = surface; window.decorView.systemUiVisibility = if (isDark()) 0 else View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR; showTab(0) }
 private fun layout(title: String) {
  root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 30, 28, 20) }
  val scroll = ScrollView(this); scroll.addView(root); shell.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
  root.addView(TextView(this).apply { text = title; textSize = 26f; setTextColor(this@MainActivity.foreground); gravity = Gravity.CENTER; setPadding(0,10,0,28) })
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
  AlertDialog.Builder(this).setOnDismissListener { if (currentTab == 0) scanner?.resume() }.setTitle("$format detectado").setMessage(value)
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

 }
}
