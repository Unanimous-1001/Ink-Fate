package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun create_kvdb_bucket() {
    val url = java.net.URL("https://kvdb.io")
    val con = url.openConnection() as java.net.HttpURLConnection
    con.requestMethod = "POST"
    con.doOutput = true
    val outputStream = con.outputStream
    outputStream.write("".toByteArray())
    outputStream.flush()
    outputStream.close()
    
    val responseCode = con.responseCode
    val text = con.inputStream.bufferedReader().use { it.readText() }
    println("--- BUCKET CREATION CODE: " + text + " --- STATUS: " + responseCode)
  }
}
