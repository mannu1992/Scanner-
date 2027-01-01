# LIC Smart Scanner (starter project)

## Included
- Camera capture using the Android camera app
- Select multiple existing image files
- Select/open an existing PDF
- Combine captured/selected images into a multi-page PDF
- Local processing; no document upload to a server

## Important limitations
- This is a starter scanner, not a complete production scanner.
- Automatic edge detection, perspective correction, OCR, handwriting recognition, spelling correction, PDF merge of existing PDFs, and export/share via FileProvider are not implemented yet.
- Android's basic camera intent is used. For a production scanner, replace it with CameraX + document edge detection.
- Handwriting recognition needs a handwriting-capable OCR service/model. Standard on-device text OCR often performs poorly on cursive doctor handwriting. Any uncertain result must be manually verified.
- Do not rely on OCR alone for medical values, diagnosis, dates, or policy details.

## Build
Open this folder in Android Studio, or connect it to a Gradle-compatible Android build workflow.
Use JDK 17 and Android Gradle Plugin 8.7.3.
