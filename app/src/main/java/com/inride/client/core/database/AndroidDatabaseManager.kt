package com.inride.client.core.database

import android.R
import android.app.AlertDialog
import android.content.DialogInterface
import android.database.Cursor
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.database.AndroidDatabaseManager.indexInfo
import java.util.LinkedList

//add your package name here example: package com.example.dbm;
//all required import files
class AndroidDatabaseManager : BaseActivity(), AdapterView.OnItemClickListener {
    // all global variables
    //in the below line Change the text 'yourCustomSqlHelper' with your custom sqlitehelper class name.
    //Do not change the variable name dbm
    var dbm: DatabaseAdapter? = null
    var tableLayout: TableLayout? = null
    var tableRowParams: TableRow.LayoutParams? = null
    var hsv: HorizontalScrollView? = null
    var mainscrollview: ScrollView? = null
    var mainLayout: LinearLayout? = null
    var tvmessage: TextView? = null
    var previous: Button? = null
    var next: Button? = null
    var select_table: Spinner? = null
    var tv: TextView? = null
    var info = indexInfo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        //in the below line Change the text 'yourCustomSqlHelper' with your custom sqlitehelper class name
        dbm = DatabaseAdapter(this@AndroidDatabaseManager)

        mainscrollview = ScrollView(this@AndroidDatabaseManager)

        //the main linear layout to which all tables spinners etc will be added.In this activity every element is created dynamically  to avoid using xml file
        mainLayout = LinearLayout(this@AndroidDatabaseManager)
        mainLayout!!.setOrientation(LinearLayout.VERTICAL)
        mainLayout!!.setBackgroundColor(Color.WHITE)
        mainLayout!!.setScrollContainer(true)
        mainscrollview!!.addView(mainLayout)

        //all required layouts are created dynamically and added to the main scrollview
        setContentView(mainscrollview)

        //the first row of layout which has a text view and spinner
        val firstrow = LinearLayout(this@AndroidDatabaseManager)
        firstrow.setPadding(0, 10, 0, 20)
        val firstrowlp = LinearLayout.LayoutParams(0, 150)
        firstrowlp.weight = 1f

        val maintext = TextView(this@AndroidDatabaseManager)
        maintext.setText("Select Table")
        maintext.setTextSize(22f)
        maintext.setLayoutParams(firstrowlp)
        select_table = Spinner(this@AndroidDatabaseManager)
        select_table!!.setLayoutParams(firstrowlp)

        firstrow.addView(maintext)
        firstrow.addView(select_table)
        mainLayout!!.addView(firstrow)

        val alc: ArrayList<Cursor?>

        //the horizontal scroll view for table if the table content doesnot fit into screen
        hsv = HorizontalScrollView(this@AndroidDatabaseManager)

        //the main table layout where the content of the sql tables will be displayed when user selects a table
        tableLayout = TableLayout(this@AndroidDatabaseManager)
        tableLayout!!.setHorizontalScrollBarEnabled(true)
        hsv!!.addView(tableLayout)

        //the second row of the layout which shows number of records in the table selected by user
        val secondrow = LinearLayout(this@AndroidDatabaseManager)
        secondrow.setPadding(0, 20, 0, 10)
        val secondrowlp = LinearLayout.LayoutParams(
            TableRow.LayoutParams.MATCH_PARENT,
            TableRow.LayoutParams.WRAP_CONTENT
        )
        secondrowlp.weight = 1f
        val secondrowtext = TextView(this@AndroidDatabaseManager)
        secondrowtext.setText("No. Of Records : ")
        secondrowtext.setTextSize(20f)
        secondrowtext.setLayoutParams(secondrowlp)
        tv = TextView(this@AndroidDatabaseManager)
        tv!!.setTextSize(20f)
        tv!!.setLayoutParams(secondrowlp)
        secondrow.addView(secondrowtext)
        secondrow.addView(tv)
        mainLayout!!.addView(secondrow)
        //A button which generates a text view from which user can write custome queries
        val customquerytext = EditText(this)
        customquerytext.setVisibility(View.GONE)
        customquerytext.setHint("Enter Your Query here and Click on Submit Query Button .Results will be displayed below")
        mainLayout!!.addView(customquerytext)

        val submitQuery = Button(this@AndroidDatabaseManager)
        submitQuery.setVisibility(View.GONE)
        submitQuery.setText("Submit Query")

        submitQuery.setBackgroundColor(Color.parseColor("#BAE7F6"))
        mainLayout!!.addView(submitQuery)

        val help = TextView(this@AndroidDatabaseManager)
        help.setText("Click on the row below to update values or delete the tuple")
        help.setPadding(0, 5, 0, 5)

        // the spinner which gives user a option to add new row , drop or delete table
        val spinnertable = Spinner(this@AndroidDatabaseManager)
        mainLayout!!.addView(spinnertable)
        mainLayout!!.addView(help)
        hsv!!.setPadding(0, 10, 0, 10)
        hsv!!.setScrollbarFadingEnabled(false)
        hsv!!.setScrollBarStyle(View.SCROLLBARS_OUTSIDE_INSET)
        mainLayout!!.addView(hsv)
        //the third layout which has buttons for the pagination of content from database
        val thirdrow = LinearLayout(this@AndroidDatabaseManager)
        previous = Button(this@AndroidDatabaseManager)
        previous!!.setText("Previous")

        previous!!.setBackgroundColor(Color.parseColor("#BAE7F6"))
        previous!!.setLayoutParams(secondrowlp)
        next = Button(this@AndroidDatabaseManager)
        next!!.setText("Next")
        next!!.setBackgroundColor(Color.parseColor("#BAE7F6"))
        next!!.setLayoutParams(secondrowlp)
        val tvblank = TextView(this)
        tvblank.setLayoutParams(secondrowlp)
        thirdrow.setPadding(0, 10, 0, 10)
        thirdrow.addView(previous)
        thirdrow.addView(tvblank)
        thirdrow.addView(next)
        mainLayout!!.addView(thirdrow)

        //the text view at the bottom of the screen which displays error or success messages after a query is executed
        tvmessage = TextView(this@AndroidDatabaseManager)

        tvmessage!!.setText("Error Messages will be displayed here")
        val Query = "SELECT name _id FROM sqlite_master WHERE type ='table'"
        tvmessage!!.setTextSize(18f)
        mainLayout!!.addView(tvmessage)

        val customQuery = Button(this@AndroidDatabaseManager)
        customQuery.setText("Custom Query")
        customQuery.setBackgroundColor(Color.parseColor("#BAE7F6"))
        mainLayout!!.addView(customQuery)
        customQuery.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                //set drop down to custom Query
                indexInfo.isCustomQuery = true
                secondrow.setVisibility(View.GONE)
                spinnertable.setVisibility(View.GONE)
                help.setVisibility(View.GONE)
                customquerytext.setVisibility(View.VISIBLE)
                submitQuery.setVisibility(View.VISIBLE)
                select_table!!.setSelection(0)
                customQuery.setVisibility(View.GONE)
            }
        })


        //when user enter a custom query in text view and clicks on submit query button
        //display results in tablelayout
        submitQuery.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                tableLayout!!.removeAllViews()
                customQuery.setVisibility(View.GONE)

                val alc2: ArrayList<Cursor?>
                val Query10 = customquerytext.getText().toString()
                Log.d("query", Query10)
                //pass the query to getdata method and get results
                alc2 = dbm!!.getData(Query10)
                val c4: Cursor? = alc2.get(0)
                val Message2 = alc2.get(1)
                Message2?.moveToLast()

                //if the query returns results display the results in table layout
                if (Message2?.getString(0).equals("Success", ignoreCase = true)) {
                    tvmessage!!.setBackgroundColor(Color.parseColor("#2ecc71"))
                    if (c4 != null) {
                        tvmessage!!.setText("Queru Executed successfully.Number of rows returned :" + c4.getCount())
                        if (c4.getCount() > 0) {
                            indexInfo.maincursor = c4
                            refreshTable(1)
                        }
                    } else {
                        tvmessage!!.setText("Queru Executed successfully")
                        refreshTable(1)
                    }
                } else {
                    //if there is any error we displayed the error message at the bottom of the screen
                    tvmessage!!.setBackgroundColor(Color.parseColor("#e74c3c"))
                    tvmessage!!.setText("Error:" + Message2?.getString(0))
                }
            }
        })
        //layout parameters for each row in the table
        tableRowParams = TableRow.LayoutParams(
            TableRow.LayoutParams.WRAP_CONTENT,
            TableRow.LayoutParams.WRAP_CONTENT
        )
        tableRowParams!!.setMargins(0, 0, 2, 0)

        // a query which returns a cursor with the list of tables in the database.We use this cursor to populate spinner in the first row
        alc = dbm!!.getData(Query)

        //the first cursor has reults of the query
        val c: Cursor? = alc.get(0)

        //the second cursor has error messages
        val Message = alc.get(1)

        Message?.moveToLast()
        val msg = Message?.getString(0)

        val tablenames = ArrayList<String?>()

        if (c != null) {
            c.moveToFirst()
            tablenames.add("click here")
            do {
                //add names of the table to tablenames array list
                tablenames.add(c.getString(0))
            } while (c.moveToNext())
        }
        //an array adapter with above created arraylist
        val tablenamesadapter: ArrayAdapter<String?> = object : ArrayAdapter<String?>(
            this@AndroidDatabaseManager,
            R.layout.simple_spinner_item, tablenames
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent)

                v.setBackgroundColor(Color.WHITE)
                val adap = v as TextView
                adap.setTextSize(20f)

                return adap
            }


            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val v = super.getDropDownView(position, convertView, parent)

                v.setBackgroundColor(Color.WHITE)

                return v
            }
        }

        tablenamesadapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item)

        if (tablenamesadapter != null) {
            //set the adpater to select_table spinner
            select_table!!.setAdapter(tablenamesadapter)
        }

        // when a table names is selecte display the table contents
        select_table!!.setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?, pos: Int, id: Long
            ) {
                if (pos == 0 && !indexInfo.isCustomQuery) {
                    secondrow.setVisibility(View.GONE)
                    hsv!!.setVisibility(View.GONE)
                    thirdrow.setVisibility(View.GONE)
                    spinnertable.setVisibility(View.GONE)
                    help.setVisibility(View.GONE)
                    tvmessage!!.setVisibility(View.GONE)
                    customquerytext.setVisibility(View.GONE)
                    submitQuery.setVisibility(View.GONE)
                    customQuery.setVisibility(View.GONE)
                }
                if (pos != 0) {
                    secondrow.setVisibility(View.VISIBLE)
                    spinnertable.setVisibility(View.VISIBLE)
                    help.setVisibility(View.VISIBLE)
                    customquerytext.setVisibility(View.GONE)
                    submitQuery.setVisibility(View.GONE)
                    customQuery.setVisibility(View.VISIBLE)
                    hsv!!.setVisibility(View.VISIBLE)

                    tvmessage!!.setVisibility(View.VISIBLE)

                    thirdrow.setVisibility(View.VISIBLE)
                    c!!.moveToPosition(pos - 1)
                    indexInfo.cursorpostion = pos - 1
                    //displaying the content of the table which is selected in the select_table spinner
                    Log.d("selected table name is", "" + c.getString(0))
                    indexInfo.table_name = c.getString(0)
                    tvmessage!!.setText("Error Messages will be displayed here")
                    tvmessage!!.setBackgroundColor(Color.WHITE)

                    //removes any data if present in the table layout
                    tableLayout!!.removeAllViews()
                    val spinnertablevalues = ArrayList<String?>()
                    spinnertablevalues.add("Click here to change this table")
                    spinnertablevalues.add("Add row to this table")
                    spinnertablevalues.add("Delete this table")
                    spinnertablevalues.add("Drop this table")
                    val spinnerArrayAdapter = ArrayAdapter<String?>(
                        getApplicationContext(),
                        R.layout.simple_spinner_dropdown_item,
                        spinnertablevalues
                    )
                    spinnerArrayAdapter.setDropDownViewResource(R.layout.simple_spinner_item)

                    // a array adapter which add values to the spinner which helps in user making changes to the table
                    val adapter: ArrayAdapter<String?> = object : ArrayAdapter<String?>(
                        this@AndroidDatabaseManager,
                        R.layout.simple_spinner_item, spinnertablevalues
                    ) {
                        override fun getView(
                            position: Int,
                            convertView: View?,
                            parent: ViewGroup
                        ): View {
                            val v = super.getView(position, convertView, parent)

                            v.setBackgroundColor(Color.WHITE)
                            val adap = v as TextView
                            adap.setTextSize(20f)

                            return adap
                        }

                        override fun getDropDownView(
                            position: Int,
                            convertView: View?,
                            parent: ViewGroup
                        ): View {
                            val v = super.getDropDownView(position, convertView, parent)

                            v.setBackgroundColor(Color.WHITE)

                            return v
                        }
                    }

                    adapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item)
                    spinnertable.setAdapter(adapter)
                    val Query2 = "select * from " + c.getString(0)
                    Log.d("", "" + Query2)

                    //getting contents of the table which user selected from the select_table spinner
                    val alc2 = dbm!!.getData(Query2)
                    val c2: Cursor? = alc2.get(0)
                    //saving cursor to the static indexinfo class which can be resued by the other functions
                    indexInfo.maincursor = c2

                    // if the cursor returned form the database is not null we display the data in table layout
                    if (c2 != null) {
                        val counts = c2.getCount()
                        indexInfo.isEmpty = false
                        Log.d("counts", "" + counts)
                        tv!!.setText("" + counts)


                        //the spinnertable has the 3 items to drop , delete , add row to the table selected by the user
                        //here we handle the 3 operations.
                        spinnertable.setOnItemSelectedListener((object :
                            AdapterView.OnItemSelectedListener {
                            override fun onItemSelected(
                                parentView: AdapterView<*>,
                                selectedItemView: View?,
                                position: Int,
                                id: Long
                            ) {
                                (parentView.getChildAt(0) as TextView).setTextColor(
                                    Color.rgb(
                                        0,
                                        0,
                                        0
                                    )
                                )
                                //when user selects to drop the table the below code in if block will be executed
                                if (spinnertable.getSelectedItem()
                                        .toString() == "Drop this table"
                                ) {
                                    // an alert dialog to confirm user selection
                                    runOnUiThread(object : Runnable {
                                        override fun run() {
                                            if (!isFinishing()) {
                                                AlertDialog.Builder(this@AndroidDatabaseManager)
                                                    .setTitle("Are you sure ?")
                                                    .setMessage("Pressing yes will remove " + indexInfo.table_name + " table from database")
                                                    .setPositiveButton(
                                                        "yes",
                                                        object : DialogInterface.OnClickListener {
                                                            // when user confirms by clicking on yes we drop the table by executing drop table query
                                                            override fun onClick(
                                                                dialog: DialogInterface?,
                                                                which: Int
                                                            ) {
                                                                val Query6 =
                                                                    "Drop table " + indexInfo.table_name
                                                                val aldropt = dbm!!.getData(Query6)
                                                                val tempc: Cursor? = aldropt.get(1)
                                                                tempc!!.moveToLast()
                                                                Log.d(
                                                                    "Drop table Mesage",
                                                                    tempc!!.getString(0)
                                                                )
                                                                if (tempc!!.getString(0).equals(
                                                                        "Success",
                                                                        ignoreCase = true
                                                                    )
                                                                ) {
                                                                    tvmessage!!.setBackgroundColor(
                                                                        Color.parseColor("#2ecc71")
                                                                    )
                                                                    tvmessage!!.setText(indexInfo.table_name + "Dropped successfully")
                                                                    refreshactivity()
                                                                } else {
                                                                    //if there is any error we displayd the error message at the bottom of the screen
                                                                    tvmessage!!.setBackgroundColor(
                                                                        Color.parseColor("#e74c3c")
                                                                    )
                                                                    tvmessage!!.setText(
                                                                        "Error:" + tempc!!.getString(
                                                                            0
                                                                        )
                                                                    )
                                                                    spinnertable.setSelection(0)
                                                                }
                                                            }
                                                        })
                                                    .setNegativeButton(
                                                        "No",
                                                        object : DialogInterface.OnClickListener {
                                                            override fun onClick(
                                                                dialog: DialogInterface?,
                                                                which: Int
                                                            ) {
                                                                spinnertable.setSelection(0)
                                                            }
                                                        })
                                                    .create().show()
                                            }
                                        }
                                    })
                                }
                                //when user selects to drop the table the below code in if block will be executed
                                if (spinnertable.getSelectedItem()
                                        .toString() == "Delete this table"
                                ) {    // an alert dialog to confirm user selection
                                    runOnUiThread(object : Runnable {
                                        override fun run() {
                                            if (!isFinishing()) {
                                                AlertDialog.Builder(this@AndroidDatabaseManager)
                                                    .setTitle("Are you sure?")
                                                    .setMessage("Clicking on yes will delete all the contents of " + indexInfo.table_name + " table from database")
                                                    .setPositiveButton(
                                                        "yes",
                                                        object : DialogInterface.OnClickListener {
                                                            // when user confirms by clicking on yes we drop the table by executing delete table query
                                                            override fun onClick(
                                                                dialog: DialogInterface?,
                                                                which: Int
                                                            ) {
                                                                val Query7 =
                                                                    "Delete  from " + indexInfo.table_name
                                                                Log.d("delete table query", Query7)
                                                                val aldeletet =
                                                                    dbm!!.getData(Query7)
                                                                val tempc: Cursor? = aldeletet.get(1)
                                                                tempc!!.moveToLast()
                                                                Log.d(
                                                                    "Delete table Mesage",
                                                                    tempc!!.getString(0)
                                                                )
                                                                if (tempc!!.getString(0).equals(
                                                                        "Success",
                                                                        ignoreCase = true
                                                                    )
                                                                ) {
                                                                    tvmessage!!.setBackgroundColor(
                                                                        Color.parseColor("#2ecc71")
                                                                    )
                                                                    tvmessage!!.setText(indexInfo.table_name + " table content deleted successfully")
                                                                    indexInfo.isEmpty = true
                                                                    refreshTable(0)
                                                                } else {
                                                                    tvmessage!!.setBackgroundColor(
                                                                        Color.parseColor("#e74c3c")
                                                                    )
                                                                    tvmessage!!.setText(
                                                                        "Error:" + tempc!!.getString(
                                                                            0
                                                                        )
                                                                    )
                                                                    spinnertable.setSelection(0)
                                                                }
                                                            }
                                                        })
                                                    .setNegativeButton(
                                                        "No",
                                                        object : DialogInterface.OnClickListener {
                                                            override fun onClick(
                                                                dialog: DialogInterface?,
                                                                which: Int
                                                            ) {
                                                                spinnertable.setSelection(0)
                                                            }
                                                        })
                                                    .create().show()
                                            }
                                        }
                                    })
                                }

                                //when user selects to add row to the table the below code in if block will be executed
                                if (spinnertable.getSelectedItem()
                                        .toString() == "Add row to this table"
                                ) {
                                    //we create a layout which has textviews with column names of the table and edittexts where
                                    //user can enter value which will be inserted into the datbase.
                                    val addnewrownames = LinkedList<TextView>()
                                    val addnewrowvalues = LinkedList<EditText>()
                                    val addrowsv = ScrollView(this@AndroidDatabaseManager)
                                    val c4: Cursor? = indexInfo.maincursor
                                    if (indexInfo.isEmpty) {
                                        getcolumnnames()
                                        for (i in indexInfo.emptytablecolumnnames!!.indices) {
                                            val cname: String? =
                                                indexInfo.emptytablecolumnnames!!.get(i)
                                            val tv = TextView(getApplicationContext())
                                            tv.setText(cname)
                                            addnewrownames.add(tv)
                                        }
                                        for (i in addnewrownames.indices) {
                                            val et = EditText(getApplicationContext())

                                            addnewrowvalues.add(et)
                                        }
                                    } else {
                                        for (i in 0..<c4!!.getColumnCount()) {
                                            val cname = c4!!.getColumnName(i)
                                            val tv = TextView(getApplicationContext())
                                            tv.setText(cname)
                                            addnewrownames.add(tv)
                                        }
                                        for (i in addnewrownames.indices) {
                                            val et = EditText(getApplicationContext())

                                            addnewrowvalues.add(et)
                                        }
                                    }
                                    val addnewlayout = RelativeLayout(this@AndroidDatabaseManager)
                                    val addnewparams = RelativeLayout.LayoutParams(
                                        RelativeLayout.LayoutParams.WRAP_CONTENT,
                                        RelativeLayout.LayoutParams.WRAP_CONTENT
                                    )
                                    addnewparams.addRule(RelativeLayout.ALIGN_PARENT_TOP)
                                    for (i in addnewrownames.indices) {
                                        val tv = addnewrownames.get(i)
                                        val et = addnewrowvalues.get(i)
                                        val t = i + 400
                                        val k = i + 500
                                        val lid = i + 600

                                        tv.setId(t)
                                        tv.setTextColor(Color.parseColor("#000000"))
                                        et.setBackgroundColor(Color.parseColor("#F2F2F2"))
                                        et.setTextColor(Color.parseColor("#000000"))
                                        et.setId(k)
                                        val ll = LinearLayout(this@AndroidDatabaseManager)
                                        val tvl = LinearLayout.LayoutParams(0, 100)
                                        tvl.weight = 1f
                                        ll.addView(tv, tvl)
                                        ll.addView(et, tvl)
                                        ll.setId(lid)

                                        Log.d("Edit Text Value", "" + et.getText().toString())

                                        val rll = RelativeLayout.LayoutParams(
                                            RelativeLayout.LayoutParams.MATCH_PARENT,
                                            RelativeLayout.LayoutParams.WRAP_CONTENT
                                        )
                                        rll.addRule(RelativeLayout.BELOW, ll.getId() - 1)
                                        rll.setMargins(0, 20, 0, 0)
                                        addnewlayout.addView(ll, rll)
                                    }
                                    addnewlayout.setBackgroundColor(Color.WHITE)
                                    addrowsv.addView(addnewlayout)
                                    Log.d("Button Clicked", "")
                                    //the above form layout which we have created above will be displayed in an alert dialog
                                    runOnUiThread(object : Runnable {
                                        override fun run() {
                                            if (!isFinishing()) {
                                                AlertDialog.Builder(this@AndroidDatabaseManager)
                                                    .setTitle("values")
                                                    .setCancelable(false)
                                                    .setView(addrowsv)
                                                    .setPositiveButton(
                                                        "Add"
                                                    ) { dialog, which ->

                                                        // after entering values if user clicks on add we take the values and run a insert query
                                                        indexInfo.index = 10
                                                        //tableLayout.removeAllViews();
                                                        //trigger select table listener to be triggerd
                                                        var Query4 =
                                                            "Insert into " + indexInfo.table_name + " ("
                                                        for (i in addnewrownames.indices) {
                                                            val tv = addnewrownames.get(i)
                                                            tv.getText().toString()
                                                            if (i == addnewrownames.size - 1) {
                                                                Query4 =
                                                                    Query4 + tv.getText()
                                                                        .toString()
                                                            } else {
                                                                Query4 =
                                                                    Query4 + tv.getText()
                                                                        .toString() + ", "
                                                            }
                                                        }
                                                        Query4 = Query4 + " ) VALUES ( "
                                                        for (i in addnewrownames.indices) {
                                                            val et = addnewrowvalues.get(i)
                                                            et.getText().toString()

                                                            if (i == addnewrownames.size - 1) {
                                                                Query4 =
                                                                    Query4 + "'" + et.getText()
                                                                        .toString() + "' ) "
                                                            } else {
                                                                Query4 =
                                                                    Query4 + "'" + et.getText()
                                                                        .toString() + "' , "
                                                            }
                                                        }
                                                        //this is the insert query which has been generated
                                                        Log.d("Insert Query", Query4)
                                                        val altc = dbm!!.getData(Query4)
                                                        val tempc: Cursor? = altc.get(1)
                                                        tempc!!.moveToLast()
                                                        Log.d(
                                                            "Add New Row",
                                                            tempc!!.getString(0)
                                                        )
                                                        if (tempc!!.getString(0).equals(
                                                                "Success",
                                                                ignoreCase = true
                                                            )
                                                        ) {
                                                            tvmessage!!.setBackgroundColor(
                                                                Color.parseColor("#2ecc71")
                                                            )
                                                            tvmessage!!.setText("New Row added succesfully to " + indexInfo.table_name)
                                                            refreshTable(0)
                                                        } else {
                                                            tvmessage!!.setBackgroundColor(
                                                                Color.parseColor("#e74c3c")
                                                            )
                                                            tvmessage!!.setText(
                                                                "Error:" + tempc!!.getString(
                                                                    0
                                                                )
                                                            )
                                                            spinnertable.setSelection(0)
                                                        }
                                                    }
                                                    .setNegativeButton(
                                                        "close",
                                                        object : DialogInterface.OnClickListener {
                                                            override fun onClick(
                                                                dialog: DialogInterface?,
                                                                which: Int
                                                            ) {
                                                                spinnertable.setSelection(0)
                                                            }
                                                        })
                                                    .create().show()
                                            }
                                        }
                                    })
                                }
                            }

                            override fun onNothingSelected(arg0: AdapterView<*>?) {
                            }
                        }))

                        //display the first row of the table with column names of the table selected by the user
                        val tableheader = TableRow(getApplicationContext())

                        tableheader.setBackgroundColor(Color.BLACK)
                        tableheader.setPadding(0, 2, 0, 2)
                        for (k in 0..<c2!!.getColumnCount()) {
                            val cell = LinearLayout(this@AndroidDatabaseManager)
                            cell.setBackgroundColor(Color.WHITE)
                            cell.setLayoutParams(tableRowParams)
                            val tableheadercolums = TextView(getApplicationContext())
                            // tableheadercolums.setBackgroundDrawable(gd);
                            tableheadercolums.setPadding(0, 0, 4, 3)
                            tableheadercolums.setText("" + c2!!.getColumnName(k))
                            tableheadercolums.setTextColor(Color.parseColor("#000000"))

                            //columsView.setLayoutParams(tableRowParams);
                            cell.addView(tableheadercolums)
                            tableheader.addView(cell)
                        }
                        tableLayout!!.addView(tableheader)
                        c2!!.moveToFirst()

                        //after displaying columnnames in the first row  we display data in the remaining columns
                        //the below paginatetbale function will display the first 10 tuples of the tables
                        //the remaining tuples can be viewed by clicking on the next button
                        paginatetable(c2!!.getCount())
                    } else {
                        //if the cursor returned from the database is empty we show that table is empty
                        help.setVisibility(View.GONE)
                        tableLayout!!.removeAllViews()
                        getcolumnnames()
                        val tableheader2 = TableRow(getApplicationContext())
                        tableheader2.setBackgroundColor(Color.BLACK)
                        tableheader2.setPadding(0, 2, 0, 2)

                        val cell = LinearLayout(this@AndroidDatabaseManager)
                        cell.setBackgroundColor(Color.WHITE)
                        cell.setLayoutParams(tableRowParams)
                        val tableheadercolums = TextView(getApplicationContext())

                        tableheadercolums.setPadding(0, 0, 4, 3)
                        tableheadercolums.setText("   Table   Is   Empty   ")
                        tableheadercolums.setTextSize(30f)
                        tableheadercolums.setTextColor(Color.RED)

                        cell.addView(tableheadercolums)
                        tableheader2.addView(cell)


                        tableLayout!!.addView(tableheader2)

                        tv!!.setText("" + 0)
                    }
                }
            }

            override fun onNothingSelected(arg0: AdapterView<*>?) {
            }
        })
    }

    //get columnnames of the empty tables and save them in a array list
    fun getcolumnnames() {
        val alc3 = dbm!!.getData("PRAGMA table_info(" + indexInfo.table_name + ")")
        val c5: Cursor? = alc3.get(0)
        indexInfo.isEmpty = true
        if (c5 != null) {
            indexInfo.isEmpty = true

            val emptytablecolumnnames = ArrayList<String?>()
            c5!!.moveToFirst()
            do {
                emptytablecolumnnames.add(c5!!.getString(1))
            } while (c5!!.moveToNext())
            indexInfo.emptytablecolumnnames = emptytablecolumnnames
        }
    }

    //displays alert dialog from which use can update or delete a row
    fun updateDeletePopup(row: Int) {
        val c2: Cursor? = indexInfo.maincursor
        // a spinner which gives options to update or delete the row which user has selected
        val spinnerArray = ArrayList<String?>()
        spinnerArray.add("Click Here to Change this row")
        spinnerArray.add("Update this row")
        spinnerArray.add("Delete this row")

        //create a layout with text values which has the column names and
        //edit texts which has the values of the row which user has selected
        val value_string: ArrayList<String?> = indexInfo.value_string!!
        val columnames = LinkedList<TextView>()
        val columvalues = LinkedList<EditText>()

        for (i in 0..<c2!!.getColumnCount()) {
            val cname = c2!!.getColumnName(i)
            val tv = TextView(getApplicationContext())
            tv.setText(cname)
            columnames.add(tv)
        }
        for (i in columnames.indices) {
            val cv = value_string.get(i)
            val et = EditText(getApplicationContext())
            value_string.add(cv)
            et.setText(cv)
            columvalues.add(et)
        }

        var lastrid = 0
        // all text views , edit texts are added to this relative layout lp
        val lp = RelativeLayout(this@AndroidDatabaseManager)
        lp.setBackgroundColor(Color.WHITE)
        val lay = RelativeLayout.LayoutParams(
            RelativeLayout.LayoutParams.WRAP_CONTENT,
            RelativeLayout.LayoutParams.WRAP_CONTENT
        )
        lay.addRule(RelativeLayout.ALIGN_PARENT_TOP)

        val updaterowsv = ScrollView(this@AndroidDatabaseManager)
        val lcrud = LinearLayout(this@AndroidDatabaseManager)

        val paramcrudtext = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        paramcrudtext.setMargins(0, 20, 0, 0)

        //spinner which displays update , delete options
        val crud_dropdown = Spinner(getApplicationContext())

        val crudadapter: ArrayAdapter<String?> = object : ArrayAdapter<String?>(
            this@AndroidDatabaseManager,
            R.layout.simple_spinner_item, spinnerArray
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent)

                v.setBackgroundColor(Color.WHITE)
                val adap = v as TextView
                adap.setTextSize(20f)

                return adap
            }


            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val v = super.getDropDownView(position, convertView, parent)

                v.setBackgroundColor(Color.WHITE)

                return v
            }
        }


        crudadapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item)

        crud_dropdown.setAdapter(crudadapter)
        lcrud.setId(setId)
        lcrud.addView(crud_dropdown, paramcrudtext)

        val rlcrudparam = RelativeLayout.LayoutParams(
            RelativeLayout.LayoutParams.MATCH_PARENT,
            RelativeLayout.LayoutParams.WRAP_CONTENT
        )
        rlcrudparam.addRule(RelativeLayout.BELOW, lastrid)

        lp.addView(lcrud, rlcrudparam)
        for (i in columnames.indices) {
            val tv = columnames.get(i)
            val et = columvalues.get(i)
            val t = i + 100
            val k = i + 200
            val lid = i + 300

            tv.setId(t)
            tv.setTextColor(Color.parseColor("#000000"))
            et.setBackgroundColor(Color.parseColor("#F2F2F2"))

            et.setTextColor(Color.parseColor("#000000"))
            et.setId(k)
            Log.d("text View Value", "" + tv.getText().toString())
            val ll = LinearLayout(this@AndroidDatabaseManager)
            ll.setBackgroundColor(Color.parseColor("#FFFFFF"))
            ll.setId(lid)
            val lpp = LinearLayout.LayoutParams(0, 100)
            lpp.weight = 1f
            tv.setLayoutParams(lpp)
            et.setLayoutParams(lpp)
            ll.addView(tv)
            ll.addView(et)

            Log.d("Edit Text Value", "" + et.getText().toString())

            val rll = RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
            )
            rll.addRule(RelativeLayout.BELOW, ll.getId() - 1)
            rll.setMargins(0, 20, 0, 0)
            lastrid = ll.getId()
            lp.addView(ll, rll)
        }

        updaterowsv.addView(lp)
        //after the layout has been created display it in a alert dialog
        runOnUiThread(object : Runnable {
            override fun run() {
                if (!isFinishing()) {
                    AlertDialog.Builder(this@AndroidDatabaseManager)
                        .setTitle("values")
                        .setView(updaterowsv)
                        .setCancelable(false)
                        .setPositiveButton(
                            "Ok",
                            object : DialogInterface.OnClickListener {
                                //this code will be executed when user changes values of edit text or spinner and clicks on ok button
                                override fun onClick(dialog: DialogInterface?, which: Int) {
                                    //get spinner value

                                    val spinner_value = crud_dropdown.getSelectedItem().toString()

                                    //it he spinner value is update this row get the values from
                                    //edit text fields generate a update query and execute it
                                    if (spinner_value.equals(
                                            "Update this row",
                                            ignoreCase = true
                                        )
                                    ) {
                                        indexInfo.index = 10
                                        var Query3 = "UPDATE " + indexInfo.table_name + " SET "

                                        for (i in columnames.indices) {
                                            val tvc = columnames.get(i)
                                            val etc = columvalues.get(i)

                                            if (etc.getText().toString() != "null") {
                                                Query3 = Query3 + tvc.getText().toString() + " = "

                                                if (i == columnames.size - 1) {
                                                    Query3 = Query3 + "'" + etc.getText()
                                                        .toString() + "'"
                                                } else {
                                                    Query3 = Query3 + "'" + etc.getText()
                                                        .toString() + "' , "
                                                }
                                            }
                                        }
                                        Query3 = Query3 + " where "
                                        for (i in columnames.indices) {
                                            val tvc = columnames.get(i)
                                            if (value_string.get(i) != "null") {
                                                Query3 = Query3 + tvc.getText().toString() + " = "

                                                if (i == columnames.size - 1) {
                                                    Query3 =
                                                        Query3 + "'" + value_string.get(i) + "' "
                                                } else {
                                                    Query3 =
                                                        Query3 + "'" + value_string.get(i) + "' and "
                                                }
                                            }
                                        }
                                        Log.d("Update Query", Query3)
                                        //dbm.getData(Query3);
                                        val aluc = dbm!!.getData(Query3)
                                        val tempc: Cursor? = aluc.get(1)
                                        tempc!!.moveToLast()
                                        Log.d("Update Mesage", tempc!!.getString(0))

                                        if (tempc!!.getString(0)
                                                .equals("Success", ignoreCase = true)
                                        ) {
                                            tvmessage!!.setBackgroundColor(Color.parseColor("#2ecc71"))
                                            tvmessage!!.setText(indexInfo.table_name + " table Updated Successfully")
                                            refreshTable(0)
                                        } else {
                                            tvmessage!!.setBackgroundColor(Color.parseColor("#e74c3c"))
                                            tvmessage!!.setText("Error:" + tempc!!.getString(0))
                                        }
                                    }

                                    //it he spinner value is delete this row get the values from
                                    //edit text fields generate a delete query and execute it
                                    if (spinner_value.equals(
                                            "Delete this row",
                                            ignoreCase = true
                                        )
                                    ) {
                                        indexInfo.index = 10
                                        var Query5 =
                                            "DELETE FROM " + indexInfo.table_name + " WHERE "

                                        for (i in columnames.indices) {
                                            val tvc = columnames.get(i)
                                            if (value_string.get(i) != "null") {
                                                Query5 = Query5 + tvc.getText().toString() + " = "

                                                if (i == columnames.size - 1) {
                                                    Query5 =
                                                        Query5 + "'" + value_string.get(i) + "' "
                                                } else {
                                                    Query5 =
                                                        Query5 + "'" + value_string.get(i) + "' and "
                                                }
                                            }
                                        }
                                        Log.d("Delete Query", Query5)

                                        dbm!!.getData(Query5)

                                        val aldc = dbm!!.getData(Query5)
                                        val tempc: Cursor? = aldc.get(1)
                                        tempc!!.moveToLast()
                                        Log.d("Update Mesage", tempc!!.getString(0))

                                        if (tempc!!.getString(0)
                                                .equals("Success", ignoreCase = true)
                                        ) {
                                            tvmessage!!.setBackgroundColor(Color.parseColor("#2ecc71"))
                                            tvmessage!!.setText("Row deleted from " + indexInfo.table_name + " table")
                                            refreshTable(0)
                                        } else {
                                            tvmessage!!.setBackgroundColor(Color.parseColor("#e74c3c"))
                                            tvmessage!!.setText("Error:" + tempc!!.getString(0))
                                        }
                                    }
                                }
                            })
                        .setNegativeButton(
                            "close",
                            object : DialogInterface.OnClickListener {
                                override fun onClick(dialog: DialogInterface?, which: Int) {
                                }
                            })
                        .create().show()
                }
            }
        })
    }

    fun refreshactivity() {
        finish()
        startActivity(getIntent())
    }

    fun refreshTable(d: Int) {
        var c3: Cursor? = null
        tableLayout!!.removeAllViews()
        if (d == 0) {
            val Query8 = "select * from " + indexInfo.table_name
            val alc3 = dbm!!.getData(Query8)
            c3 = alc3.get(0)
            //saving cursor to the static indexinfo class which can be resued by the other functions
            indexInfo.maincursor = c3
        }
        if (d == 1) {
            c3 = indexInfo.maincursor
        }
        // if the cursor returened form tha database is not null we display the data in table layout
        if (c3 != null) {
            val counts = c3!!.getCount()

            Log.d("counts", "" + counts)
            tv!!.setText("" + counts)
            val tableheader = TableRow(getApplicationContext())

            tableheader.setBackgroundColor(Color.BLACK)
            tableheader.setPadding(0, 2, 0, 2)
            for (k in 0..<c3!!.getColumnCount()) {
                val cell = LinearLayout(this@AndroidDatabaseManager)
                cell.setBackgroundColor(Color.WHITE)
                cell.setLayoutParams(tableRowParams)
                val tableheadercolums = TextView(getApplicationContext())
                tableheadercolums.setPadding(0, 0, 4, 3)
                tableheadercolums.setText("" + c3!!.getColumnName(k))
                tableheadercolums.setTextColor(Color.parseColor("#000000"))
                cell.addView(tableheadercolums)
                tableheader.addView(cell)
            }
            tableLayout!!.addView(tableheader)
            c3!!.moveToFirst()

            //after displaying column names in the first row  we display data in the remaining columns
            //the below paginate table function will display the first 10 tuples of the tables
            //the remaining tuples can be viewed by clicking on the next button
            paginatetable(c3!!.getCount())
        } else {
            val tableheader2 = TableRow(getApplicationContext())
            tableheader2.setBackgroundColor(Color.BLACK)
            tableheader2.setPadding(0, 2, 0, 2)

            val cell = LinearLayout(this@AndroidDatabaseManager)
            cell.setBackgroundColor(Color.WHITE)
            cell.setLayoutParams(tableRowParams)

            val tableheadercolums = TextView(getApplicationContext())
            tableheadercolums.setPadding(0, 0, 4, 3)
            tableheadercolums.setText("   Table   Is   Empty   ")
            tableheadercolums.setTextSize(30f)
            tableheadercolums.setTextColor(Color.RED)

            cell.addView(tableheadercolums)
            tableheader2.addView(cell)


            tableLayout!!.addView(tableheader2)

            tv!!.setText("" + 0)
        }
    }

    //the function which displays tuples from database in a table layout
    fun paginatetable(number: Int) {
        val c3: Cursor? = indexInfo.maincursor
        indexInfo.numberofpages = (c3!!.getCount() / 10) + 1
        indexInfo.currentpage = 1
        c3!!.moveToFirst()
        var currentrow = 0

        //display the first 10 tuples of the table selected by user
        do {
            val tableRow = TableRow(getApplicationContext())
            tableRow.setBackgroundColor(Color.BLACK)
            tableRow.setPadding(0, 2, 0, 2)

            for (j in 0..<c3!!.getColumnCount()) {
                val cell = LinearLayout(this)
                cell.setBackgroundColor(Color.WHITE)
                cell.setLayoutParams(tableRowParams)
                val columsView = TextView(getApplicationContext())

                columsView.setText("" + c3!!.getString(j))
                columsView.setTextColor(Color.parseColor("#000000"))
                columsView.setPadding(0, 0, 4, 3)
                cell.addView(columsView)
                tableRow.addView(cell)
            }

            tableRow.setVisibility(View.VISIBLE)
            currentrow = currentrow + 1
            //we create listener for each table row when clicked a alert dialog will be displayed
            //from where user can update or delete the row
            tableRow.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    val value_string = ArrayList<String?>()
                    for (i in 0..<c3!!.getColumnCount()) {
                        val llcolumn = tableRow.getChildAt(i) as LinearLayout
                        val tc = llcolumn.getChildAt(0) as TextView

                        val cv = tc.getText().toString()
                        value_string.add(cv)
                    }
                    indexInfo.value_string = value_string
                    //the below function will display the alert dialog
                    updateDeletePopup(0)
                }
            })
            tableLayout!!.addView(tableRow)
        } while (c3!!.moveToNext() && currentrow < 10)

        indexInfo.index = currentrow


        // when user clicks on the previous button update the table with the previous 10 tuples from the database
        previous!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                val tobestartindex: Int = (indexInfo.currentpage - 2) * 10

                //if the tbale layout has the first 10 tuples then toast that this is the first page
                if (indexInfo.currentpage == 1) {
                    Toast.makeText(
                        getApplicationContext(),
                        "This is the first page",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    indexInfo.currentpage = indexInfo.currentpage - 1
                    c3!!.moveToPosition(tobestartindex)

                    var decider = true
                    for (i in 1..<tableLayout!!.getChildCount()) {
                        val tableRow = tableLayout!!.getChildAt(i) as TableRow


                        if (decider) {
                            tableRow.setVisibility(View.VISIBLE)
                            for (j in 0..<tableRow.getChildCount()) {
                                val llcolumn = tableRow.getChildAt(j) as LinearLayout
                                val columsView = llcolumn.getChildAt(0) as TextView

                                columsView.setText("" + c3!!.getString(j))
                            }
                            decider = !c3!!.isLast()
                            if (!c3!!.isLast()) {
                                c3!!.moveToNext()
                            }
                        } else {
                            tableRow.setVisibility(View.GONE)
                        }
                    }

                    indexInfo.index = tobestartindex

                    Log.d("index =", "" + indexInfo.index)
                }
            }
        })

        // when user clicks on the next button update the table with the next 10 tuples from the database
        next!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                //if there are no tuples to be shown toast that this the last page

                if (indexInfo.currentpage >= indexInfo.numberofpages) {
                    Toast.makeText(
                        getApplicationContext(),
                        "This is the last page",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    indexInfo.currentpage = indexInfo.currentpage + 1
                    var decider = true


                    for (i in 1..<tableLayout!!.getChildCount()) {
                        val tableRow = tableLayout!!.getChildAt(i) as TableRow


                        if (decider) {
                            tableRow.setVisibility(View.VISIBLE)
                            for (j in 0..<tableRow.getChildCount()) {
                                val llcolumn = tableRow.getChildAt(j) as LinearLayout
                                val columsView = llcolumn.getChildAt(0) as TextView

                                columsView.setText("" + c3!!.getString(j))
                            }
                            decider = !c3!!.isLast()
                            if (!c3!!.isLast()) {
                                c3!!.moveToNext()
                            }
                        } else {
                            tableRow.setVisibility(View.GONE)
                        }
                    }
                }
            }
        })
    }

    override fun onItemClick(arg0: AdapterView<*>?, arg1: View?, arg2: Int, arg3: Long) {
        // TODO Auto-generated method stub
    }

    //a static class to save cursor,table values etc which is used by functions to share data in the program.
    object indexInfo {
        var index: Int = 10
        var numberofpages: Int = 0
        var currentpage: Int = 0
        var table_name: String = ""
        var maincursor: Cursor? = null
        var cursorpostion: Int = 0
        var value_string: ArrayList<String?>? = null
        var tableheadernames: ArrayList<String?>? = null
        var emptytablecolumnnames: ArrayList<String?>? = null
        var isEmpty: Boolean = false
        var isCustomQuery: Boolean = false
    }

    companion object {
        const val setId: Int = 299
    }
}