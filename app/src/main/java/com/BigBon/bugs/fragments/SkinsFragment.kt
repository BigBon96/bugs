package com.BigBon.bugs.fragments

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.BigBon.bugs.R
import com.BigBon.bugs.models.BugSkin
import com.BigBon.bugs.models.BugType

/**
 * Вкладка "Скины" — редактор внешнего вида жуков.
 * 3 базовых набора + возможность создать кастомный и сохранить его.
 */
class SkinsFragment : Fragment() {

    private lateinit var containerSkins: LinearLayout
    private lateinit var btnSaveCustom: Button
    private lateinit var btnResetCustom: Button

    // Текущий редактируемый скин
    private var currentSkin: BugSkin = BugSkin.defaultSkins().first()
    private var selectedBaseSkin: BugSkin? = null

    // Элементы редактора
    private lateinit var editTextSkinName: EditText
    private lateinit var seekBarSize: SeekBar
    private lateinit var textViewSizeValue: TextView
    private lateinit var radioGroupTexture: RadioGroup
    private lateinit var radioGroupAntenna: RadioGroup
    private lateinit var colorNormal: View
    private lateinit var colorFast: View
    private lateinit var colorRare: View
    private lateinit var textColorNormal: TextView
    private lateinit var textColorFast: TextView
    private lateinit var textColorRare: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_skins, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        containerSkins = view.findViewById(R.id.containerSkins)
        btnSaveCustom = view.findViewById(R.id.btnSaveCustom)
        btnResetCustom = view.findViewById(R.id.btnResetCustom)

        setupEditorViews(view)
        loadCurrentSkin()
        displaySkins()
        setupButtons()
    }

    private fun setupEditorViews(view: View) {
        editTextSkinName = view.findViewById(R.id.editTextSkinName)
        seekBarSize = view.findViewById(R.id.seekBarSize)
        textViewSizeValue = view.findViewById(R.id.textViewSizeValue)
        radioGroupTexture = view.findViewById(R.id.radioGroupTexture)
        radioGroupAntenna = view.findViewById(R.id.radioGroupAntenna)
        colorNormal = view.findViewById(R.id.colorNormal)
        colorFast = view.findViewById(R.id.colorFast)
        colorRare = view.findViewById(R.id.colorRare)
        textColorNormal = view.findViewById(R.id.textColorNormal)
        textColorFast = view.findViewById(R.id.textColorFast)
        textColorRare = view.findViewById(R.id.textColorRare)

        seekBarSize.max = 100
        seekBarSize.progress = 50
        textViewSizeValue.text = "1.0x"

        seekBarSize.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val scale = 0.5f + progress / 100f
                textViewSizeValue.text = String.format("%.1fx", scale)
                currentSkin = currentSkin.copy(sizeScale = scale)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        radioGroupTexture.setOnCheckedChangeListener { _, checkedId ->
            currentSkin = when (checkedId) {
                R.id.radioTextureSolid -> currentSkin.copy(texture = "solid")
                R.id.radioTextureStripe -> currentSkin.copy(texture = "stripe")
                R.id.radioTextureSpots -> currentSkin.copy(texture = "spots")
                else -> currentSkin
            }
        }

        radioGroupAntenna.setOnCheckedChangeListener { _, checkedId ->
            currentSkin = when (checkedId) {
                R.id.radioAntennaThin -> currentSkin.copy(antennaType = "thin")
                R.id.radioAntennaThick -> currentSkin.copy(antennaType = "thick")
                R.id.radioAntennaCurly -> currentSkin.copy(antennaType = "curly")
                else -> currentSkin
            }
        }

        colorNormal.setOnClickListener { pickColorFor(BugType.NORMAL) }
        colorFast.setOnClickListener { pickColorFor(BugType.FAST) }
        colorRare.setOnClickListener { pickColorFor(BugType.RARE) }
    }

    private fun pickColorFor(type: BugType) {
        val colors = intArrayOf(
            Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW, Color.CYAN,
            Color.MAGENTA, Color.rgb(255, 165, 0), Color.BLACK, Color.WHITE,
            Color.rgb(139, 69, 19),   // коричневый
            Color.rgb(255, 165, 0),   // оранжевый
            Color.rgb(255, 215, 0),   // золотой
            Color.rgb(0, 255, 128),   // неоновый
            Color.rgb(0, 100, 200)    // морской
        )
        val names = arrayOf(
            "Красный", "Зелёный", "Синий", "Жёлтый", "Голубой",
            "Пурпурный", "Оранжевый", "Чёрный", "Белый",
            "Коричневый", "Оранжевый 2", "Золотой",
            "Неоновый", "Морской"
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Цвет для ${type.name}")
            .setItems(names) { _, which ->
                val color = colors[which]
                val rgb = "${Color.red(color)},${Color.green(color)},${Color.blue(color)}"
                val newColors = currentSkin.typeColors.toMutableMap()
                newColors[type] = rgb
                currentSkin = currentSkin.copy(typeColors = newColors)
                updateColorPreviews()
            }
            .show()
    }

    private fun updateColorPreviews() {
        colorNormal.setBackgroundColor(currentSkin.getColor(BugType.NORMAL))
        colorFast.setBackgroundColor(currentSkin.getColor(BugType.FAST))
        colorRare.setBackgroundColor(currentSkin.getColor(BugType.RARE))
        textColorNormal.text = currentSkin.typeColors[BugType.NORMAL] ?: ""
        textColorFast.text = currentSkin.typeColors[BugType.FAST] ?: ""
        textColorRare.text = currentSkin.typeColors[BugType.RARE] ?: ""
    }

    private fun loadCurrentSkin() {
        val savedSkin = BugSkin.load(requireContext())
        currentSkin = savedSkin
        selectedBaseSkin = BugSkin.defaultSkins().find { it.name == savedSkin.name }

        editTextSkinName.setText(currentSkin.name)
        seekBarSize.progress = ((currentSkin.sizeScale - 0.5f) * 100).toInt().coerceIn(0, 100)
        textViewSizeValue.text = String.format("%.1fx", currentSkin.sizeScale)

        when (currentSkin.texture) {
            "solid" -> radioGroupTexture.check(R.id.radioTextureSolid)
            "stripe" -> radioGroupTexture.check(R.id.radioTextureStripe)
            "spots" -> radioGroupTexture.check(R.id.radioTextureSpots)
        }
        when (currentSkin.antennaType) {
            "thin" -> radioGroupAntenna.check(R.id.radioAntennaThin)
            "thick" -> radioGroupAntenna.check(R.id.radioAntennaThick)
            "curly" -> radioGroupAntenna.check(R.id.radioAntennaCurly)
        }

        updateColorPreviews()
    }

    private fun displaySkins() {
        containerSkins.removeAllViews()

        val baseSkins = BugSkin.defaultSkins()
        val savedSkins = BugSkin.getSavedSkins(requireContext())

        // Базовые скины
        TextView(requireContext()).apply {
            text = "Базовые наборы"
            textSize = 18f
            setPadding(0, 0, 0, 16)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }.also { containerSkins.addView(it) }

        baseSkins.forEach { skin ->
            addSkinCard(skin, isBase = true)
        }

        // Сохранённые скины
        if (savedSkins.isNotEmpty()) {
            TextView(requireContext()).apply {
                text = "Сохранённые наборы"
                textSize = 18f
                setPadding(0, 32, 0, 16)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            }.also { containerSkins.addView(it) }

            savedSkins.forEach { skin ->
                addSkinCard(skin, isBase = false)
            }
        }
    }

    private fun addSkinCard(skin: BugSkin, isBase: Boolean) {
        val card = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 16, 24, 16)
            setBackgroundColor(Color.WHITE)
            elevation = 4f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16
            }
            isClickable = true
            isFocusable = true
        }

        // Название
        card.addView(TextView(requireContext()).apply {
            text = skin.name
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 8)
        })

        // Превью цветов
        val previewRow = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
        }

        BugType.values().forEach { type ->
            val colorView = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(48, 48).apply {
                    marginEnd = 8
                }
                setBackgroundColor(skin.getColor(type))
            }
            previewRow.addView(colorView)
        }
        card.addView(previewRow)

        // Информация о параметрах
        card.addView(TextView(requireContext()).apply {
            text = "Размер: ${String.format("%.1f", skin.sizeScale)}x | " +
                   "Текстура: ${skin.texture} | " +
                   "Усики: ${skin.antennaType}"
            textSize = 12f
            setPadding(0, 8, 0, 0)
        })

        // Кнопки действий
        val buttonsRow = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.END
            setPadding(0, 16, 0, 0)
        }

        if (isBase) {
            val btnApply = Button(requireContext()).apply {
                text = "Выбрать"
                setOnClickListener {
                    selectSkin(skin)
                }
            }
            val btnCustomize = Button(requireContext()).apply {
                text = "Настроить"
                setOnClickListener {
                    startCustomizing(skin)
                }
            }
            buttonsRow.addView(btnApply)
            buttonsRow.addView(btnCustomize)
        } else {
            val btnApply = Button(requireContext()).apply {
                text = "Выбрать"
                setOnClickListener {
                    selectSkin(skin)
                }
            }
            val btnDelete = Button(requireContext()).apply {
                text = "Удалить"
                setOnClickListener {
                    deleteSkin(skin)
                }
            }
            buttonsRow.addView(btnApply)
            buttonsRow.addView(btnDelete)
        }
        card.addView(buttonsRow)

        containerSkins.addView(card)
    }

    private fun selectSkin(skin: BugSkin) {
        BugSkin.saveActive(requireContext(), skin)
        currentSkin = skin
        Toast.makeText(requireContext(), "Скин '${skin.name}' применён", Toast.LENGTH_SHORT).show()
    }

    private fun startCustomizing(baseSkin: BugSkin) {
        selectedBaseSkin = baseSkin
        currentSkin = baseSkin.copy(name = "${baseSkin.name} (копия)")
        editTextSkinName.setText(currentSkin.name)
        seekBarSize.progress = ((currentSkin.sizeScale - 0.5f) * 100).toInt().coerceIn(0, 100)
        updateColorPreviews()
        Toast.makeText(requireContext(), "Настройте скин и сохраните", Toast.LENGTH_SHORT).show()
    }

    private fun deleteSkin(skin: BugSkin) {
        AlertDialog.Builder(requireContext())
            .setTitle("Удалить скин?")
            .setMessage("Скин '${skin.name}' будет удалён.")
            .setPositiveButton("Удалить") { _, _ ->
                BugSkin.deleteSkinSet(requireContext(), skin.name)
                displaySkins()
                Toast.makeText(requireContext(), "Скин удалён", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun setupButtons() {
        btnSaveCustom.setOnClickListener {
            saveCustomSkin()
        }

        btnResetCustom.setOnClickListener {
            resetEditor()
        }
    }

    private fun saveCustomSkin() {
        val name = editTextSkinName.text.toString().trim()
        if (name.isEmpty()) {
            Toast.makeText(requireContext(), "Введите название скина", Toast.LENGTH_SHORT).show()
            return
        }

        val skinToSave = currentSkin.copy(name = name)
        BugSkin.saveSkinSet(requireContext(), skinToSave)
        BugSkin.saveActive(requireContext(), skinToSave)
        displaySkins()
        Toast.makeText(requireContext(), "Скин '$name' сохранён и применён", Toast.LENGTH_SHORT).show()
    }

    private fun resetEditor() {
        currentSkin = selectedBaseSkin ?: BugSkin.defaultSkins().first()
        editTextSkinName.setText(currentSkin.name)
        seekBarSize.progress = ((currentSkin.sizeScale - 0.5f) * 100).toInt().coerceIn(0, 100)
        textViewSizeValue.text = String.format("%.1fx", currentSkin.sizeScale)

        when (currentSkin.texture) {
            "solid" -> radioGroupTexture.check(R.id.radioTextureSolid)
            "stripe" -> radioGroupTexture.check(R.id.radioTextureStripe)
            "spots" -> radioGroupTexture.check(R.id.radioTextureSpots)
        }
        when (currentSkin.antennaType) {
            "thin" -> radioGroupAntenna.check(R.id.radioAntennaThin)
            "thick" -> radioGroupAntenna.check(R.id.radioAntennaThick)
            "curly" -> radioGroupAntenna.check(R.id.radioAntennaCurly)
        }

        updateColorPreviews()
    }
}
