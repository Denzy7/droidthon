package com.denzygames.droidthon

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import com.denzygames.droidthon.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Example of a call to a native method

        copyPythonStdlib()
        setExternalFilesDir(getExternalFilesDir(null)?.absolutePath ?: "")
        initPython()

        binding.btRunPython.setOnClickListener{
            val input = binding.etInputPython.text.toString()
            val ouput = runPythonToString(input)
            val console = binding.tvOutput.text.toString()
            val appended = ">>> " + input + "\n" + ouput + console
            binding.tvOutput.text = appended
        }

        binding.btClearConsole.setOnClickListener{
            binding.tvOutput.text = ""
        }
    }

    private fun  IcopyFromAssets(path: String, dest: String)
    {
        val files = assets.list(path) ?: return
        val destDir = File(dest, path)
        if(!destDir.exists()) destDir.mkdirs()

        for(file in files)
        {
            val recpath = "${path}/${file}"
            val recfiles = assets.list(recpath)
            if(recfiles?.isNotEmpty() == true)
            {
                IcopyFromAssets(recpath, dest)
            }else{
                assets.open(recpath).use { input->
                    FileOutputStream(File(destDir,file)).use { output ->
                        input.copyTo(output)
                    }
                }
            }
        }
    }

    private fun copyPythonStdlib()
    {
        val copyDirs = listOf("python-stdlib", "lib-dynload")

        val stdlib = File(getExternalFilesDir(null), copyDirs[0])
        if(stdlib.exists() && stdlib.isDirectory)
            return

        val dialog = AlertDialog.Builder(this)
            .setTitle("Copying stdlib")
            .setMessage("Do not exit!")
            .setCancelable(false)
            .create()
        dialog.show()

        CoroutineScope(Dispatchers.IO).launch {
            for(copyDir in copyDirs)
            {
                IcopyFromAssets(copyDir, getExternalFilesDir(null)!!.absolutePath)
            }
            withContext(Dispatchers.Main)
            {
                dialog.dismiss()
                Snackbar.make(findViewById(android.R.id.content), "Done copying stdlib!", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    /**
     * A native method that is implemented by the 'droidthon' native library,
     * which is packaged with this application.
     */
    external fun stringFromJNI(): String
    external fun setExternalFilesDir(path: String)
    external  fun initPython()
    external fun runPythonToString(pythoncode: String): String
    companion object {
        // Used to load the 'droidthon' library on application startup.
        init {
            System.loadLibrary("droidthon")
        }
    }
}