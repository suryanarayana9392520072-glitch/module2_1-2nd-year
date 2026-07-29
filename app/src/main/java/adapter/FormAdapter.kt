package com.project.module2.adapter // Changed package

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputLayout // Import TextInputLayout
import com.project.module2.R // Fixed import
import com.project.module2.model.FormField // Fixed import

class FormAdapter(
    private val formFields: List<FormField>,
    private val listener: FormSubmitListener
) : RecyclerView.Adapter<FormAdapter.FormViewHolder>() {

    private val formData = mutableMapOf<FormField, String>()

    interface FormSubmitListener {
        fun onFormFieldChanged(field: FormField, value: String)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FormViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_form_field, parent, false)
        return FormViewHolder(view)
    }

    override fun onBindViewHolder(holder: FormViewHolder, position: Int) {
        val field = formFields[position]
        holder.bind(field)
    }

    override fun getItemCount() = formFields.size

    fun getFormData(): Map<FormField, String> = formData

    inner class FormViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val labelTextView: TextView = itemView.findViewById(R.id.labelTextView)
        private val inputEditText: EditText = itemView.findViewById(R.id.inputEditText)
        private val dropdownSpinner: Spinner = itemView.findViewById(R.id.dropdownSpinner)
        private val checkbox: CheckBox = itemView.findViewById(R.id.checkbox)
        private val textInputLayout: TextInputLayout = itemView.findViewById(R.id.textInputLayout)
        private val requiredIndicator: TextView = itemView.findViewById(R.id.requiredIndicator)

        fun bind(field: FormField) {
            labelTextView.text = field.label

            // Show required indicator
            if (field.isRequired) {
                requiredIndicator.visibility = View.VISIBLE
            } else {
                requiredIndicator.visibility = View.GONE
            }

            // Set hint
            field.hint?.let { hintText ->
                textInputLayout.hint = hintText
                inputEditText.hint = hintText
            }

            // Set default value if exists
            field.defaultValue?.let {
                formData[field] = it
            }

            // Show appropriate input type based on field type
            when (field.fieldType) {
                "text", "email", "number" -> {
                    inputEditText.visibility = View.VISIBLE
                    dropdownSpinner.visibility = View.GONE
                    checkbox.visibility = View.GONE
                    textInputLayout.visibility = View.VISIBLE

                    // Set input type
                    when (field.fieldType) {
                        "email" -> inputEditText.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                        "number" -> inputEditText.inputType = android.text.InputType.TYPE_CLASS_NUMBER
                        else -> inputEditText.inputType = android.text.InputType.TYPE_CLASS_TEXT
                    }

                    // Set default value
                    field.defaultValue?.let { defaultValue ->
                        inputEditText.setText(defaultValue)
                        formData[field] = defaultValue
                    }

                    inputEditText.addTextChangedListener(object : TextWatcher {
                        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                        override fun afterTextChanged(s: Editable?) {
                            val value = s.toString()
                            formData[field] = value
                            listener.onFormFieldChanged(field, value)
                        }
                    })
                }

                "dropdown" -> {
                    inputEditText.visibility = View.GONE
                    textInputLayout.visibility = View.GONE
                    dropdownSpinner.visibility = View.VISIBLE
                    checkbox.visibility = View.GONE

                    // Set up spinner with options
                    val options = field.options ?: listOf("Select option")
                    val adapter = ArrayAdapter(itemView.context, android.R.layout.simple_spinner_item, options)
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    dropdownSpinner.adapter = adapter

                    // Set default selection
                    field.defaultValue?.let { defaultValue ->
                        val position = options.indexOf(defaultValue)
                        if (position >= 0) {
                            dropdownSpinner.setSelection(position)
                            formData[field] = defaultValue
                        }
                    } ?: run {
                        if (options.isNotEmpty()) {
                            formData[field] = options[0]
                        }
                    }

                    dropdownSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                            if (position >= 0) {
                                val value = options[position]
                                formData[field] = value
                                listener.onFormFieldChanged(field, value)
                            }
                        }
                        override fun onNothingSelected(parent: AdapterView<*>?) {}
                    }
                }

                "checkbox" -> {
                    inputEditText.visibility = View.GONE
                    textInputLayout.visibility = View.GONE
                    dropdownSpinner.visibility = View.GONE
                    checkbox.visibility = View.VISIBLE

                    checkbox.text = field.label
                    val isChecked = field.defaultValue?.toBoolean() ?: false
                    checkbox.isChecked = isChecked
                    formData[field] = isChecked.toString()

                    checkbox.setOnCheckedChangeListener { _, isChecked ->
                        val value = isChecked.toString()
                        formData[field] = value
                        listener.onFormFieldChanged(field, value)
                    }
                }
            }
        }
    }
}