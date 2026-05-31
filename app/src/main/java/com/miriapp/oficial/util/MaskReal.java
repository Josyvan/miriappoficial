package com.miriapp.oficial.util;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import java.lang.ref.WeakReference;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Created by josivan-nt on 11/01/2018.
 */

public class MaskReal implements TextWatcher {

    private final WeakReference<EditText> editTextWeakReference;
    private final Locale locale;

    public MaskReal(EditText editText, Locale locale) {
        this.editTextWeakReference = new WeakReference<EditText>(editText);
        this.locale = locale != null ? locale : Locale.getDefault();
    }

    public MaskReal(EditText editText) {
        this.editTextWeakReference = new WeakReference<EditText>(editText);
        this.locale = Locale.getDefault();
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {

    }

    @Override
    public void afterTextChanged(Editable editable) {

        EditText editText = editTextWeakReference.get();

        if (editText == null) return;

        try {

            editText.removeTextChangedListener(this);

            String valor = editable.toString();

            if(valor.isEmpty()){

                editText.setText("0,00");
                editText.setSelection(editText.getText().length());

                return;
            }

            BigDecimal parsed =
                    parseToBigDecimal(valor, locale);

            String formatted =
                    NumberFormat
                            .getCurrencyInstance(locale)
                            .format(parsed);

            editText.setText(formatted);

            int posicao = formatted.length();

            if(posicao > editText.getText().length()){

                posicao = editText.getText().length();
            }

            editText.setSelection(posicao);

        } catch (Exception e){

            e.printStackTrace();

        } finally {

            editText.addTextChangedListener(this);
        }
    }
    private BigDecimal parseToBigDecimal(
            String value,
            Locale locale) {

        try {

            String replaceable =
                    String.format(
                            "[%s,.\\s]",
                            NumberFormat
                                    .getCurrencyInstance(locale)
                                    .getCurrency()
                                    .getSymbol());

            String cleanString =
                    value.replaceAll(replaceable, "");

            if(cleanString.isEmpty()){

                cleanString = "0";
            }

            return new BigDecimal(cleanString)
                    .setScale(2, BigDecimal.ROUND_FLOOR)
                    .divide(
                            new BigDecimal(100),
                            BigDecimal.ROUND_FLOOR);

        } catch (Exception e){

            return BigDecimal.ZERO;
        }
    }

}
