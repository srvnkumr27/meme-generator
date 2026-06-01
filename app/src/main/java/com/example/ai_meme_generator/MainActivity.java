package com.example.ai_meme_generator;

import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends AppCompatActivity {

    private ImageView imageView;
    private EditText editTextTop;
    private EditText editTextBottom;

    private Button btnUpload;
    private Button btnGenerate;
    private Button btnSave;

    private Bitmap originalBitmap;
    private Bitmap generatedBitmap;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            loadImage(uri);
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imageView = findViewById(R.id.imageView);

        editTextTop = findViewById(R.id.editTextTop);
        editTextBottom = findViewById(R.id.editTextBottom);

        btnUpload = findViewById(R.id.btnUpload);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnSave = findViewById(R.id.btnSave);

        btnUpload.setOnClickListener(v ->
                imagePicker.launch("image/*"));

        btnGenerate.setOnClickListener(v ->
                generateMeme());

        btnSave.setOnClickListener(v ->
                saveMeme());
    }

    private void loadImage(Uri uri) {

        try {

            InputStream inputStream =
                    getContentResolver().openInputStream(uri);

            originalBitmap =
                    BitmapFactory.decodeStream(inputStream);

            imageView.setImageBitmap(originalBitmap);

            Toast.makeText(
                    this,
                    "Image Loaded",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Failed To Load Image",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void generateMeme() {

        if (originalBitmap == null) {

            Toast.makeText(
                    this,
                    "Upload Image First",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        generatedBitmap = Bitmap.createBitmap(
                originalBitmap.getWidth(),
                originalBitmap.getHeight(),
                Bitmap.Config.ARGB_8888
        );

        Canvas canvas = new Canvas(generatedBitmap);

        // Draw original image
        canvas.drawBitmap(originalBitmap, 0, 0, null);

        String topText =
                editTextTop.getText().toString().trim();

        String bottomText =
                editTextBottom.getText().toString().trim();

        float textSize =
                originalBitmap.getWidth() / 10f;

        float centerX =
                originalBitmap.getWidth() / 2f;

        Paint strokePaint = new Paint();
        strokePaint.setColor(Color.BLACK);
        strokePaint.setTextSize(textSize);
        strokePaint.setTypeface(Typeface.DEFAULT_BOLD);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(8);
        strokePaint.setTextAlign(Paint.Align.CENTER);
        strokePaint.setAntiAlias(true);

        Paint textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(textSize);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setAntiAlias(true);

        // Top text
        canvas.drawText(
                topText,
                centerX,
                textSize + 30,
                strokePaint
        );

        canvas.drawText(
                topText,
                centerX,
                textSize + 30,
                textPaint
        );

        // Bottom text
        float bottomY =
                originalBitmap.getHeight() - 50;

        canvas.drawText(
                bottomText,
                centerX,
                bottomY,
                strokePaint
        );

        canvas.drawText(
                bottomText,
                centerX,
                bottomY,
                textPaint
        );

        imageView.setImageBitmap(generatedBitmap);

        Toast.makeText(
                this,
                "Meme Generated!",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void saveMeme() {

        if (generatedBitmap == null) {

            Toast.makeText(
                    this,
                    "Generate Meme First",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        try {

            String fileName =
                    "Meme_" +
                            System.currentTimeMillis()
                            + ".png";

            ContentValues values =
                    new ContentValues();

            values.put(
                    MediaStore.Images.Media.DISPLAY_NAME,
                    fileName
            );

            values.put(
                    MediaStore.Images.Media.MIME_TYPE,
                    "image/png"
            );

            values.put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "Pictures/Memes"
            );

            Uri uri =
                    getContentResolver().insert(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            values
                    );

            if (uri == null) {

                Toast.makeText(
                        this,
                        "Save Failed",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            OutputStream outputStream =
                    getContentResolver()
                            .openOutputStream(uri);

            generatedBitmap.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    outputStream
            );

            outputStream.flush();
            outputStream.close();

            Toast.makeText(
                    this,
                    "Saved To Pictures/Memes",
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Error: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();

            e.printStackTrace();
        }
    }
}