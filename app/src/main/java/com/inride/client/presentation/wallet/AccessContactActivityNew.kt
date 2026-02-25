package com.inride.client.presentation.wallet

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.ContactsContract
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.activity.BaseActivity
import com.inride.client.common.Preferences
import com.inride.client.databinding.MyContactLayoutBinding
import dagger.hilt.android.AndroidEntryPoint

data class ContactModel(val name: String, val phoneNumber: String)

@AndroidEntryPoint
class AccessContactActivityNew : BaseActivity() {

    private lateinit var binding: MyContactLayoutBinding
    private val viewModel: WalletViewModel by viewModels()
    private lateinit var adapter: ContactsAdapter
    private var allContacts = mutableListOf<ContactModel>()
    private val PERMISSION_REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = MyContactLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeUI()
        checkAndLoadContacts()
    }

    private fun initializeUI() {
        adapter = ContactsAdapter(emptyList()) { contact ->
            onContactSelected(contact)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@AccessContactActivityNew)
            adapter = this@AccessContactActivityNew.adapter
        }

        binding.toolBar.rrBackView.setOnClickListener {
            finish()
        }

        binding.newPhoneNumberBtn.setOnClickListener {
            val intent = Intent(this, LoginMobileActivityNew::class.java)
            startActivity(intent)
        }

        binding.searchEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterContacts(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun checkAndLoadContacts() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_CONTACTS),
                PERMISSION_REQUEST_CODE
            )
        } else {
            loadContacts()
        }
    }

    private fun loadContacts() {
        allContacts.clear()
        val cursor = contentResolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            null, null, null,
            ContactsContract.Contacts.DISPLAY_NAME
        )

        cursor?.use {
            while (it.moveToNext()) {
                val nameIndex = it.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                val idIndex = it.getColumnIndex(ContactsContract.Contacts._ID)
                val name = it.getString(nameIndex)
                val contactId = it.getString(idIndex)

                val phoneCursor = contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    null,
                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = " + contactId,
                    null, null
                )

                phoneCursor?.use { pc ->
                    if (pc.moveToFirst()) {
                        val phoneIndex = pc.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        val phoneNumber = pc.getString(phoneIndex)
                        allContacts.add(ContactModel(name, phoneNumber))
                    }
                }
            }
        }

        adapter.updateData(allContacts)
    }

    private fun filterContacts(query: String) {
        val filtered = if (query.isEmpty()) {
            allContacts
        } else {
            allContacts.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.phoneNumber.contains(query)
            }
        }
        adapter.updateData(filtered)
    }

    private fun onContactSelected(contact: ContactModel) {
        Preferences.save(this, Preferences.CreditUserName, contact.name)
        Preferences.save(this, Preferences.CreditUserNumber, contact.phoneNumber)
        val intent = Intent()
        intent.putExtra("phoneNumber", contact.phoneNumber)
        intent.putExtra("name", contact.name)
        setResult(RESULT_OK, intent)
        finish()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadContacts()
            } else {
                Toast.makeText(this, "Permission denied to read contacts", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

class LoginMobileActivityNew : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
}

class ContactsAdapter(
    private var contacts: List<ContactModel>,
    private val onContactClick: (ContactModel) -> Unit
) : RecyclerView.Adapter<ContactsAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        fun bind(contact: ContactModel) {
            itemView.findViewById<android.widget.TextView>(R.id.txtName).text = contact.name
            itemView.findViewById<android.widget.TextView>(R.id.txtContact).text = contact.phoneNumber
            itemView.setOnClickListener { onContactClick(contact) }
        }
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.contact_list_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(contacts[position])
    }

    override fun getItemCount(): Int = contacts.size

    fun updateData(newContacts: List<ContactModel>) {
        contacts = newContacts
        notifyDataSetChanged()
    }
}
