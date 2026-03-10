package com.suitexen.fluffly.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;

import com.suitexen.fluffly.data.entity.*;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.UnitValue;


import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Utility class to export comprehensive pet data as PDF
 * Includes: Pet Profile, Health Records, Daily Routines, Expenses, Events
 */
public class PetDataExporter {

    private static final String TAG = "PetDataExporter";
    private static final DeviceRgb PRIMARY_COLOR = new DeviceRgb(0, 150, 136); // Teal
    private static final DeviceRgb SECONDARY_COLOR = new DeviceRgb(255, 152, 0); // Orange
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private static final SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());

    /**
     * Main export method
     */
    public static File exportPetDataToPdf(
            Context context,
            Pet pet,
            List<VaccinationRecord> vaccinations,
            List<MedicationRecord> medications,
            List<WeightRecord> weights,
            List<VetVisitRecord> vetVisits,
            List<AllergyRecord> allergies,
            List<SymptomRecord> symptoms,
            List<FeedingScheduleRecord> feedingSchedules,
            List<WalkingExerciseRecord> exercises,
            List<PottyLogRecord> pottyLogs,
            List<DailyGroomingRecord> grooming,
            List<PlaytimeRecord> playtimes,
            List<DailyMedicationRecord> dailyMedications,
            List<ExpenseRecord> expenses,
            List<EventRecord> events
    ) {
        try {
            // Create file
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            String fileName = pet.getName().replaceAll(" ", "_") + "_Profile_" +
                    System.currentTimeMillis() + ".pdf";
            File pdfFile = new File(downloadsDir, fileName);

            // Initialize PDF
            PdfWriter writer = new PdfWriter(pdfFile);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // Add content sections
            addHeader(document, pet, context);
            addBasicInfo(document, pet);
            addHealthRecords(document, vaccinations, medications, weights, vetVisits, allergies, symptoms);
            addDailyRoutines(document, feedingSchedules, exercises, pottyLogs, grooming, playtimes, dailyMedications);
            addExpenses(document, expenses);
            addEvents(document, events);
            addFooter(document);

            document.close();

            Log.d(TAG, "PDF created successfully: " + pdfFile.getAbsolutePath());
            return pdfFile;

        } catch (Exception e) {
            Log.e(TAG, "Error creating PDF: " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * Header with pet photo and name
     */
    private static void addHeader(Document document, Pet pet, Context context) {
        try {
            // Title
            Paragraph title = new Paragraph("PET PROFILE REPORT")
                    .setFontSize(24)
                    .setBold()
                    .setFontColor(PRIMARY_COLOR)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(10);
            document.add(title);

            // Pet photo (if available)
            if (pet.getImagePath() != null && !pet.getImagePath().isEmpty()) {
                try {
                    Uri imageUri = Uri.parse(pet.getImagePath());
                    InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                    if (bitmap != null) {
                        ByteArrayOutputStream stream = new ByteArrayOutputStream();
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                        byte[] byteArray = stream.toByteArray();

                        Image petImage = new Image(ImageDataFactory.create(byteArray));
                        petImage.setWidth(150);
                        petImage.setHeight(150);
                        petImage.setHorizontalAlignment(HorizontalAlignment.CENTER);
                        document.add(petImage);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error loading pet image", e);
                }
            }

            // Pet name
            Paragraph petName = new Paragraph(pet.getName())
                    .setFontSize(20)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginTop(10);
            document.add(petName);

            // Generated date
            Paragraph generatedDate = new Paragraph("Generated on: " + dateFormat.format(new Date()))
                    .setFontSize(10)
                    .setItalic()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(generatedDate);

        } catch (Exception e) {
            Log.e(TAG, "Error in addHeader", e);
        }
    }

    /**
     * Basic Pet Information
     */
    private static void addBasicInfo(Document document, Pet pet) {
        addSectionTitle(document, "BASIC INFORMATION");

        float[] columnWidths = {1, 2};
        Table table = new Table(UnitValue.createPercentArray(columnWidths));
        table.setWidth(UnitValue.createPercentValue(100));

        addTableRow(table, "Pet Type:", pet.getPetType() != null ? pet.getPetType() : "--");
        addTableRow(table, "Breed:", pet.getBreed() != null ? pet.getBreed() : "--");
        addTableRow(table, "Age:", pet.getAge() + " years");
        addTableRow(table, "Gender:", pet.getGender() != null ? pet.getGender() : "--");
        addTableRow(table, "Birthday:", pet.getBirthday() != null && !pet.getBirthday().isEmpty() ? pet.getBirthday() : "--");
        addTableRow(table, "Weight:", pet.getCurrentWeight() > 0 ? pet.getCurrentWeight() + " " + pet.getWeightUnit() : "--");
        addTableRow(table, "Height:", pet.getHeight() > 0 ? pet.getHeight() + " " + pet.getHeightUnit() : "--");
        addTableRow(table, "Color/Markings:", pet.getColorMarkings() != null && !pet.getColorMarkings().isEmpty() ? pet.getColorMarkings() : "--");
        addTableRow(table, "Microchip ID:", pet.getMicrochipId() != null && !pet.getMicrochipId().isEmpty() ? pet.getMicrochipId() : "--");

        document.add(table);
        document.add(new Paragraph("\n"));
    }

    /**
     * Health & Medical Records
     */
    private static void addHealthRecords(
            Document document,
            List<VaccinationRecord> vaccinations,
            List<MedicationRecord> medications,
            List<WeightRecord> weights,
            List<VetVisitRecord> vetVisits,
            List<AllergyRecord> allergies,
            List<SymptomRecord> symptoms
    ) {
        addSectionTitle(document, "HEALTH & MEDICAL RECORDS");

        // Vaccinations
        if (vaccinations != null && !vaccinations.isEmpty()) {
            addSubsectionTitle(document, "Vaccination History");
            Table vaccineTable = new Table(UnitValue.createPercentArray(new float[]{2, 1.5f, 1.5f, 2}));
            vaccineTable.setWidth(UnitValue.createPercentValue(100));

            addHeaderRow(vaccineTable, "Vaccine Name", "Date Given", "Next Due", "Vet Clinic");

            for (VaccinationRecord v : vaccinations) {
                vaccineTable.addCell(v.getVaccineName());
                vaccineTable.addCell(dateFormat.format(new Date(v.getDateAdministered())));
                vaccineTable.addCell(dateFormat.format(new Date(v.getNextDueDate())));
                vaccineTable.addCell(v.getVetClinicName() != null ? v.getVetClinicName() : "--");
            }
            document.add(vaccineTable);
            document.add(new Paragraph("\n"));
        }

        // Medications
        if (medications != null && !medications.isEmpty()) {
            addSubsectionTitle(document, "Medication Records");
            Table medTable = new Table(UnitValue.createPercentArray(new float[]{2, 1.5f, 1.5f, 1.5f, 1.5f}));
            medTable.setWidth(UnitValue.createPercentValue(100));

            addHeaderRow(medTable, "Medicine", "Dosage", "Frequency", "Start Date", "End Date");

            for (MedicationRecord m : medications) {
                medTable.addCell(m.getMedicineName());
                medTable.addCell(m.getDosage());
                medTable.addCell(m.getFrequency());
                medTable.addCell(dateFormat.format(new Date(m.getStartDate())));
                medTable.addCell(dateFormat.format(new Date(m.getEndDate())));
            }
            document.add(medTable);
            document.add(new Paragraph("\n"));
        }

        // Weight History
        if (weights != null && !weights.isEmpty()) {
            addSubsectionTitle(document, "Weight History");
            Table weightTable = new Table(UnitValue.createPercentArray(new float[]{1.5f, 1.5f, 3}));
            weightTable.setWidth(UnitValue.createPercentValue(100));

            addHeaderRow(weightTable, "Date", "Weight", "Notes");

            for (WeightRecord w : weights) {
                weightTable.addCell(dateFormat.format(new Date(w.getDate())));
                weightTable.addCell(w.getWeightValue() + " " + w.getUnit());
                weightTable.addCell(w.getNote() != null ? w.getNote() : "--");
            }
            document.add(weightTable);
            document.add(new Paragraph("\n"));
        }

        // Vet Visits
        if (vetVisits != null && !vetVisits.isEmpty()) {
            addSubsectionTitle(document, "Veterinary Visits");
            Table vetTable = new Table(UnitValue.createPercentArray(new float[]{1.5f, 1.5f, 2, 2, 1}));
            vetTable.setWidth(UnitValue.createPercentValue(100));

            addHeaderRow(vetTable, "Date", "Vet Name", "Reason", "Diagnosis", "Cost");

            for (VetVisitRecord v : vetVisits) {
                vetTable.addCell(dateFormat.format(new Date(v.getVisitDate())));
                vetTable.addCell(v.getVetName());
                vetTable.addCell(v.getReasonForVisit());
                vetTable.addCell(v.getDiagnosis() != null ? v.getDiagnosis() : "--");
                vetTable.addCell("$" + String.format("%.2f", v.getTotalCost()));
            }
            document.add(vetTable);
            document.add(new Paragraph("\n"));
        }

        // Allergies
        if (allergies != null && !allergies.isEmpty()) {
            addSubsectionTitle(document, "Allergy Records");
            Table allergyTable = new Table(UnitValue.createPercentArray(new float[]{2, 1.5f, 1.5f, 3}));
            allergyTable.setWidth(UnitValue.createPercentValue(100));

            addHeaderRow(allergyTable, "Allergen", "Type", "Severity", "Reaction Details");

            for (AllergyRecord a : allergies) {
                allergyTable.addCell(a.getAllergenName());
                allergyTable.addCell(a.getAllergyType());
                allergyTable.addCell(a.getSeverity());
                allergyTable.addCell(a.getReactionDetails() != null ? a.getReactionDetails() : "--");
            }
            document.add(allergyTable);
            document.add(new Paragraph("\n"));
        }

        // Symptoms
        if (symptoms != null && !symptoms.isEmpty()) {
            addSubsectionTitle(document, "Symptom Log");
            Table symptomTable = new Table(UnitValue.createPercentArray(new float[]{1.5f, 2, 1.5f, 3}));
            symptomTable.setWidth(UnitValue.createPercentValue(100));

            addHeaderRow(symptomTable, "Date", "Symptom", "Duration", "Observations");

            for (SymptomRecord s : symptoms) {
                symptomTable.addCell(dateFormat.format(new Date(s.getDateTime())));
                symptomTable.addCell(s.getSymptom());
                symptomTable.addCell(s.getDuration());
                symptomTable.addCell(s.getObservationNote() != null ? s.getObservationNote() : "--");
            }
            document.add(symptomTable);
            document.add(new Paragraph("\n"));
        }
    }

    /**
     * Daily Routines
     */
    private static void addDailyRoutines(
            Document document,
            List<FeedingScheduleRecord> feeding,
            List<WalkingExerciseRecord> exercises,
            List<PottyLogRecord> pottyLogs,
            List<DailyGroomingRecord> grooming,
            List<PlaytimeRecord> playtimes,
            List<DailyMedicationRecord> dailyMeds
    ) {
        addSectionTitle(document, "DAILY ROUTINES");

        // Feeding Schedule
        if (feeding != null && !feeding.isEmpty()) {
            addSubsectionTitle(document, "Feeding Schedule");
            Table feedTable = new Table(UnitValue.createPercentArray(new float[]{1.5f, 1.5f, 2, 1.5f}));
            feedTable.setWidth(UnitValue.createPercentValue(100));

            addHeaderRow(feedTable, "Meal", "Time", "Food Type", "Portion");

            for (FeedingScheduleRecord f : feeding) {
                feedTable.addCell(f.getMealName());
                feedTable.addCell(f.getTime());
                feedTable.addCell(f.getFoodType());
                feedTable.addCell(f.getPortionSize());
            }
            document.add(feedTable);
            document.add(new Paragraph("\n"));
        }

        // Exercise
        if (exercises != null && !exercises.isEmpty()) {
            addSubsectionTitle(document, "Exercise Schedule");
            Table exerciseTable = new Table(UnitValue.createPercentArray(new float[]{2, 1.5f, 1.5f, 1.5f}));
            exerciseTable.setWidth(UnitValue.createPercentValue(100));

            addHeaderRow(exerciseTable, "Activity", "Start Time", "Duration (min)", "Distance");

            for (WalkingExerciseRecord e : exercises) {
                exerciseTable.addCell(e.getActivityType());
                exerciseTable.addCell(e.getStartTime());
                exerciseTable.addCell(String.valueOf(e.getDuration()));
                exerciseTable.addCell(e.getDistance() != null ? e.getDistance() : "--");
            }
            document.add(exerciseTable);
            document.add(new Paragraph("\n"));
        }

        // Grooming
        if (grooming != null && !grooming.isEmpty()) {
            addSubsectionTitle(document, "Grooming Schedule");
            Table groomTable = new Table(UnitValue.createPercentArray(new float[]{2, 1.5f, 1.5f}));
            groomTable.setWidth(UnitValue.createPercentValue(100));

            addHeaderRow(groomTable, "Task", "Frequency", "Reminder Time");

            for (DailyGroomingRecord g : grooming) {
                groomTable.addCell(g.getTaskName());
                groomTable.addCell(g.getFrequency());
                groomTable.addCell(g.getReminder());
            }
            document.add(groomTable);
            document.add(new Paragraph("\n"));
        }

        // Playtime
        if (playtimes != null && !playtimes.isEmpty()) {
            addSubsectionTitle(document, "Playtime Records");
            Table playTable = new Table(UnitValue.createPercentArray(new float[]{2, 1.5f, 3}));
            playTable.setWidth(UnitValue.createPercentValue(100));

            addHeaderRow(playTable, "Activity", "Time Spent (min)", "Notes");

            for (PlaytimeRecord p : playtimes) {
                playTable.addCell(p.getActivity());
                playTable.addCell(String.valueOf(p.getTimeSpent()));
                playTable.addCell(p.getNotes() != null ? p.getNotes() : "--");
            }
            document.add(playTable);
            document.add(new Paragraph("\n"));
        }
    }

    /**
     * Expense Records
     */
    private static void addExpenses(Document document, List<ExpenseRecord> expenses) {
        if (expenses == null || expenses.isEmpty()) return;

        addSectionTitle(document, "EXPENSE RECORDS");

        Table expenseTable = new Table(UnitValue.createPercentArray(new float[]{1.5f, 2, 1.5f, 3}));
        expenseTable.setWidth(UnitValue.createPercentValue(100));

        addHeaderRow(expenseTable, "Date", "Category", "Amount", "Notes");

        double totalExpense = 0;
        for (ExpenseRecord e : expenses) {
            expenseTable.addCell(dateFormat.format(new Date(e.getDate())));
            expenseTable.addCell(e.getCategory());
            expenseTable.addCell("$" + String.format("%.2f", e.getAmount()));
            expenseTable.addCell(e.getNote() != null ? e.getNote() : "--");
            totalExpense += e.getAmount();
        }
        document.add(expenseTable);

        Paragraph total = new Paragraph("Total Expenses: $" + String.format("%.2f", totalExpense))
                .setBold()
                .setFontSize(12)
                .setTextAlignment(TextAlignment.RIGHT)
                .setMarginTop(5);
        document.add(total);
        document.add(new Paragraph("\n"));
    }

    /**
     * Event Records
     */
    private static void addEvents(Document document, List<EventRecord> events) {
        if (events == null || events.isEmpty()) return;

        addSectionTitle(document, "UPCOMING EVENTS");

        Table eventTable = new Table(UnitValue.createPercentArray(new float[]{2, 1.5f, 1.5f, 3}));
        eventTable.setWidth(UnitValue.createPercentValue(100));

        addHeaderRow(eventTable, "Event", "Date", "Time", "Notes");

        for (EventRecord e : events) {
            eventTable.addCell(e.getTitle());
            eventTable.addCell(dateFormat.format(new Date(e.getDate())));
            eventTable.addCell(e.getTime() != null ? e.getTime() : "--");
            eventTable.addCell(e.getNote() != null ? e.getNote() : "--");
        }
        document.add(eventTable);
        document.add(new Paragraph("\n"));
    }

    /**
     * Footer
     */
    private static void addFooter(Document document) {
        Paragraph footer = new Paragraph("End of Report • Generated by Fluffy Pet Care App")
                .setFontSize(8)
                .setItalic()
                .setFontColor(ColorConstants.GRAY)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(20);
        document.add(footer);
    }

    // Helper methods
    private static void addSectionTitle(Document document, String title) {
        Paragraph sectionTitle = new Paragraph(title)
                .setFontSize(16)
                .setBold()
                .setFontColor(PRIMARY_COLOR)
                .setMarginTop(10)
                .setMarginBottom(5);
        document.add(sectionTitle);
    }

    private static void addSubsectionTitle(Document document, String title) {
        Paragraph subsectionTitle = new Paragraph(title)
                .setFontSize(12)
                .setBold()
                .setFontColor(SECONDARY_COLOR)
                .setMarginTop(5)
                .setMarginBottom(3);
        document.add(subsectionTitle);
    }

    private static void addTableRow(Table table, String label, String value) {
        table.addCell(new Cell().add(new Paragraph(label).setBold()).setBorder(null));
        table.addCell(new Cell().add(new Paragraph(value)).setBorder(null));
    }

    private static void addHeaderRow(Table table, String... headers) {
        for (String header : headers) {
            Cell cell = new Cell()
                    .add(new Paragraph(header).setBold().setFontColor(ColorConstants.WHITE))
                    .setBackgroundColor(PRIMARY_COLOR)
                    .setTextAlignment(TextAlignment.CENTER);
            table.addHeaderCell(cell);
        }
    }
}