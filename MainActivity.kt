override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    try {
        boot()
    } catch (t: Throwable) {
        showCrash(t)
    }
}

private fun showCrash(t: Throwable) {
    val sw = java.io.StringWriter()
    t.printStackTrace(java.io.PrintWriter(sw))
    val text = sw.toString()
    runCatching { java.io.File(filesDir, "crash.txt").writeText(text) }
    val tv = TextView(this).apply {
        this.text = text
        textSize = 10f
        setTextIsSelectable(true)
        setPadding(30, 30, 30, 30)
    }
    setContentView(ScrollView(this).apply { addView(tv) })
}

private fun boot() {
    // onCreate-এর আগের পুরো বডিটা এখানে বসান
    // (setContentView(R.layout.activity_main) থেকে ensurePermissions() পর্যন্ত)
}
