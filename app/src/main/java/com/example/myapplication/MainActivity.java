package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {
    private TextView Display;
    private TextView HistoryDisplay; // 新增历史记录显示
    private String inp = "";
    private double fnum = 0;
    private String op = "";
    private boolean reset = false;
    private String lstop = "";
    private double lstoth = 0;
    private boolean lsteq = false;
    private ArrayList<String> historyList = new ArrayList<>();
    private static final int MAX_HISTORY_SIZE = 8;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "CalculatorPrefs";
    private static final String KEY_INPUT = "input";
    private static final String KEY_FIRST_NUM = "firstNum";
    private static final String KEY_OPERATOR = "operator";
    private static final String KEY_RESET_FLAG = "resetFlag";
    private static final String KEY_LAST_OPERATOR = "lastOperator";
    private static final String KEY_LAST_OPERAND = "lastOperand";
    private static final String KEY_LAST_EQUALS = "lastEquals";
    private static final String KEY_HISTORY = "history";
    private static final String KEY_DISPLAY = "display";
    private void setUpNumber() {
        int[] numbers = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9,
                R.id.btn_decimal
        };
        for (int btn : numbers) {
            findViewById(btn).setOnClickListener(
                    v -> {
                        lsteq = false;
                        Button bt = (Button) v;
                        String ipt = bt.getText().toString();
                        if (reset) {
                            inp = "";
                            reset = false;
                        }
                        if (ipt.equals(".")) {
                            if (inp.contains("."))
                                return;
                            if (inp.isEmpty())
                                inp = "0";
                        }
                        inp += ipt;
                        Display.setText(inp);
                    }
            );
        }
    }
    private void setUpSign() {
        int [] signs = {
                R.id.btn_add, R.id.btn_subtract,
                R.id.btn_multiply, R.id.btn_divide
        };
        for (int btn : signs) {
            findViewById(btn).setOnClickListener(v -> {
                lsteq = false;
                if (inp.isEmpty()) {
                    return;
                }
                try {
                    fnum = Double.parseDouble(inp);
                    op = ((Button) v).getText().toString();
                    reset = true;
                } catch (NumberFormatException e) {
                    Display.setText("Error");
                    inp = "";
                    op = "";
                    reset = true;
                }
            });
        }
        findViewById(R.id.btn_equals).setOnClickListener(v -> calculateResult());
    }

    private void restoreSavedData() {
        inp = sharedPreferences.getString(KEY_INPUT, "");
        fnum = Double.longBitsToDouble(sharedPreferences.getLong(KEY_FIRST_NUM, Double.doubleToLongBits(0)));
        op = sharedPreferences.getString(KEY_OPERATOR, "");
        reset = sharedPreferences.getBoolean(KEY_RESET_FLAG, false);
        lstop = sharedPreferences.getString(KEY_LAST_OPERATOR, "");
        lstoth = Double.longBitsToDouble(sharedPreferences.getLong(KEY_LAST_OPERAND, Double.doubleToLongBits(0)));
        lsteq = sharedPreferences.getBoolean(KEY_LAST_EQUALS, false);

        String savedDisplay = sharedPreferences.getString(KEY_DISPLAY, "0");
        Display.setText(savedDisplay);

        String historyString = sharedPreferences.getString(KEY_HISTORY, "");
        if (!historyString.isEmpty()) {
            String[] historyArray = historyString.split("\\|\\|\\|");
            historyList.clear();
            for (String record : historyArray) {
                if (!record.trim().isEmpty()) {
                    historyList.add(record);
                }
            }
        }

        while (historyList.size() > MAX_HISTORY_SIZE) {
            historyList.remove(0);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateHistoryDisplay();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        saveData();
    }

    private void saveData() {
        SharedPreferences.Editor editor = sharedPreferences.edit();

        editor.putString(KEY_INPUT, inp);
        editor.putLong(KEY_FIRST_NUM, Double.doubleToRawLongBits(fnum));
        editor.putString(KEY_OPERATOR, op);
        editor.putBoolean(KEY_RESET_FLAG, reset);
        editor.putString(KEY_LAST_OPERATOR, lstop);
        editor.putLong(KEY_LAST_OPERAND, Double.doubleToRawLongBits(lstoth));
        editor.putBoolean(KEY_LAST_EQUALS, lsteq);

        editor.putString(KEY_DISPLAY, Display.getText().toString());

        StringBuilder historyBuilder = new StringBuilder();
        for (String record : historyList) {
            historyBuilder.append(record).append("|||");
        }
        editor.putString(KEY_HISTORY, historyBuilder.toString());

        editor.apply();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Display = findViewById(R.id.display);
        HistoryDisplay = findViewById(R.id.history);

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        restoreSavedData();

        setUpNumber();
        setUpSign();
        setupFunction();
        updateHistoryDisplay();
    }
    private void updateHistoryDisplay() {
        if (historyList.isEmpty()) {
            HistoryDisplay.setText("");
            return;
        }

        StringBuilder historyText = new StringBuilder();
        for (int i = 0; i < historyList.size(); i++)
            historyText.append(historyList.get(i)).append("\n");
        HistoryDisplay.setText(historyText.toString());
    }

    private void addToHistory(String record) {
        if (record == null || record.trim().isEmpty() || record.contains("Error"))
            return;
        historyList.add(record);
        if (historyList.size() > MAX_HISTORY_SIZE)
            historyList.remove(0);
        updateHistoryDisplay();
        saveData();
    }

    private void calculateResult() {
        if (inp.isEmpty() || (!lsteq && op.isEmpty()))
            return;

        double oth;
        String nop = op;
        if (lsteq) {
            oth = lstoth;
            nop = lstop;
        } else {
            try {
                oth = Double.parseDouble(inp);
            } catch (NumberFormatException e) {
                Display.setText("Error");
                inp = "";
                op = "";
                reset = true;
                return;
            }
        }

        double result = 0;
        String expression = "";

        switch (nop) {
            case "+":
                result = fnum + oth;
                expression = formatNumber(fnum) + " + " + formatNumber(oth);
                break;
            case "-":
                result = fnum - oth;
                expression = formatNumber(fnum) + " - " + formatNumber(oth);
                break;
            case "×":
                result = fnum * oth;
                expression = formatNumber(fnum) + " × " + formatNumber(oth);
                break;
            case "÷":
                if (oth != 0) {
                    result = fnum / oth;
                    expression = formatNumber(fnum) + " ÷ " + formatNumber(oth);
                } else {
                    Display.setText("Error");
                    inp = "";
                    op = "";
                    reset = true;
                    return;
                }
                break;
            default:
                Display.setText("An Unexpected Error Occured");
                return;
        }

        // 格式化结果显示
        String resultText;
        if (result == (long) result) {
            resultText = String.valueOf((long) result);
            inp = resultText;
        } else {
            // 移除末尾多余的0
            resultText = String.format("%.8f", result).replaceAll("0*$", "").replaceAll("\\.$", "");
            inp = resultText;
        }

        Display.setText(inp);

        // 添加历史记录
        String historyRecord = expression + " = " + formatNumber(Double.parseDouble(resultText));
        addToHistory(historyRecord);

        reset = true;
        lstop = nop;
        lstoth = oth;
        op = "";
        lsteq = true;
        fnum = result;
    }

    private String formatNumber(double num) {
        if (num == (long) num) {
            return String.valueOf((long) num);
        } else {
            @SuppressLint("DefaultLocale") String formatted = String.format("%.8f", num).replaceAll("0*$", "").replaceAll("\\.$", "");
            return formatted;
        }
    }

    private void setupFunction() {
        findViewById(R.id.btn_clear).setOnClickListener(v -> {
            lsteq = false;
            inp = "";
            fnum = 0;
            op = "";
            Display.setText("0");
            saveData();
        });
        findViewById(R.id.btn_clear).setOnLongClickListener(v -> {
            historyList.clear();
            updateHistoryDisplay();
            saveData();
            Toast.makeText(MainActivity.this, "历史记录已清除", Toast.LENGTH_SHORT).show();
            return true;
        });
    }
}