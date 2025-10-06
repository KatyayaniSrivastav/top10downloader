package com.example.top10downloader

import android.os.AsyncTask
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.MalformedURLException
import java.net.URL

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"


        private const val STATE_URL = "feedUrl"
        private const val STATE_LIMIT = "feedLimit"
    }


    private var feedUrl =
        "https://rss.applemarketingtools.com/api/v2/us/apps/top-free/%d/apps.json"
    private var feedLimit = 10


    private var feedCachedUrl = "INVALIDATED"

    private lateinit var listApps: ListView


    // ------------------- Activity lifecycle --------------------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        listApps = findViewById(R.id.xmlListView)


        if (savedInstanceState != null) {
            feedUrl = savedInstanceState.getString(STATE_URL, feedUrl)
            feedLimit = savedInstanceState.getInt(STATE_LIMIT, feedLimit)
        }

        Log.d(TAG, "onCreate: starting first download")
        downloadUrl(String.format(feedUrl, feedLimit))
        Log.d(TAG, "onCreate: done")
    }


    override fun onSaveInstanceState(outState: Bundle) {

        outState.putString(STATE_URL, feedUrl)
        outState.putInt(STATE_LIMIT, feedLimit)
        super.onSaveInstanceState(outState)
    }



    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.feed_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {

            R.id.mnuFree -> {
                feedUrl = "https://rss.applemarketingtools.com/api/v2/us/apps/top-free/%d/apps.json"
            }

            R.id.mnuPaid -> {
                feedUrl = "https://rss.applemarketingtools.com/api/v2/us/apps/top-paid/%d/apps.json"
            }

            R.id.mnuSongs -> {
                feedUrl = "https://rss.applemarketingtools.com/api/v2/us/music/most-played/%d/songs.json"
            }

            R.id.mnu10, R.id.mnu25 -> {
                val newLimit = if (item.itemId == R.id.mnu10) 10 else 25
                if (!item.isChecked) {
                    item.isChecked = true
                    feedLimit = newLimit
                    Log.d(TAG, "feedLimit changed to $feedLimit")
                } else {
                    Log.d(TAG, "feedLimit unchanged ($feedLimit)")
                    return true
                }
            }


            R.id.mnuRefresh -> {
                feedCachedUrl = "INVALIDATED"
                Log.d(TAG, "Refresh selected – feedCachedUrl reset")
            }

            else -> return super.onOptionsItemSelected(item)
        }

        downloadUrl(String.format(feedUrl, feedLimit))
        return true
    }



    private fun downloadUrl(feedUrl: String) {

        if (!feedUrl.equals(feedCachedUrl, ignoreCase = true)) {
            Log.d(TAG, "downloadUrl: starting download for $feedUrl")
            val downloadData = DownloadData(this, listApps)
            downloadData.execute(feedUrl)


            feedCachedUrl = feedUrl
        } else {
            Log.d(TAG, "downloadUrl: URL not changed – skipping download")
        }
    }


    
    private class DownloadData(
        val context: MainActivity,
        val listView: ListView
    ) : AsyncTask<String, Void, String>() {

        companion object {
            private const val TAG = "DownloadData"
        }

        override fun doInBackground(vararg params: String?): String {
            return downloadXML(params[0]) ?: ""
        }

        override fun onPostExecute(result: String) {
            super.onPostExecute(result)
            Log.d(TAG, "onPostExecute: data length ${result.length}")

            val parseApplications = ParseApplications()
            parseApplications.parse(result)

            val feedAdapter = FeedAdapter(
                context,
                R.layout.list_record,
                parseApplications.getApplications()
            )
            listView.adapter = feedAdapter
        }

        private fun downloadXML(urlPath: String?): String? {
            if (urlPath == null) return null
            val xmlResult = StringBuilder()

            try {
                val url = URL(urlPath)
                val connection = url.openConnection() as HttpURLConnection
                val response = connection.responseCode
                Log.d(TAG, "downloadXML: Response code $response")

                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val inputBuffer = CharArray(500)
                var charsRead: Int

                while (true) {
                    charsRead = reader.read(inputBuffer)
                    if (charsRead < 0) break
                    if (charsRead > 0) xmlResult.append(inputBuffer, 0, charsRead)
                }

                reader.close()
                return xmlResult.toString()

            } catch (e: MalformedURLException) {
                Log.e(TAG, "downloadXML: Invalid URL ${e.message}")
            } catch (e: IOException) {
                Log.e(TAG, "downloadXML: IO Exception ${e.message}")
            } catch (e: SecurityException) {
                Log.e(TAG, "downloadXML: Security Exception ${e.message}")
            }
            return null
        }
    }
}
