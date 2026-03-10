package com.suitexen.fluffly.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.suitexen.fluffly.data.database.AppDatabase;
import com.suitexen.fluffly.data.entity.MedicationRecord;
import com.suitexen.fluffly.data.entity.SymptomRecord;
import com.suitexen.fluffly.data.entity.VaccinationRecord;
import com.suitexen.fluffly.data.entity.VetVisitRecord;
import com.suitexen.fluffly.data.entity.WeightRecord;
import com.suitexen.fluffly.models.EventItem;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class CalendarViewModel extends AndroidViewModel {

    private static final String TAG = "CalendarViewModel";
    private final AppDatabase database;
    private final MediatorLiveData<List<EventItem>> aggregatedEvents = new MediatorLiveData<>();

    // Local caches
    private List<VaccinationRecord> vaccineList = new ArrayList<>();
    private List<MedicationRecord> medicationList = new ArrayList<>();
    private List<VetVisitRecord> vetList = new ArrayList<>();
    private List<WeightRecord> weightList = new ArrayList<>();
    private List<SymptomRecord> symptomList = new ArrayList<>();

    public CalendarViewModel(@NonNull Application application) {
        super(application);
        database = AppDatabase.getInstance(application);
    }

    public LiveData<List<EventItem>> getEventsForPet(int petId) {
        // 1. Fetch Sources
        LiveData<List<VaccinationRecord>> vaccinesSrc = database.healthMedicalDao().getVaccinationsByPetId(petId);
        LiveData<List<MedicationRecord>> medsSrc = database.healthMedicalDao().getMedicationsByPetId(petId);
        LiveData<List<VetVisitRecord>> vetSrc = database.healthMedicalDao().getVetVisitsByPetId(petId);
        LiveData<List<WeightRecord>> weightSrc = database.healthMedicalDao().getWeightsByPetId(petId);
        LiveData<List<SymptomRecord>> symptomSrc = database.healthMedicalDao().getSymptomsByPetId(petId);

        // 2. Add Sources to Mediator
        aggregatedEvents.addSource(vaccinesSrc, list -> {
            vaccineList = (list != null) ? list : new ArrayList<>();
            processAllData();
        });
        aggregatedEvents.addSource(medsSrc, list -> {
            medicationList = (list != null) ? list : new ArrayList<>();
            processAllData();
        });
        aggregatedEvents.addSource(vetSrc, list -> {
            vetList = (list != null) ? list : new ArrayList<>();
            processAllData();
        });
        aggregatedEvents.addSource(weightSrc, list -> {
            weightList = (list != null) ? list : new ArrayList<>();
            processAllData();
        });
        aggregatedEvents.addSource(symptomSrc, list -> {
            symptomList = (list != null) ? list : new ArrayList<>();
            processAllData();
        });

        return aggregatedEvents;
    }

    private void processAllData() {
        List<EventItem> masterList = new ArrayList<>();

        // --- A. VACCINATIONS ---
        for (VaccinationRecord rec : vaccineList) {
            masterList.add(new EventItem(
                    rec.getId(),
                    "Vaccine: " + rec.getVaccineName(),
                    "Administered at: " + (rec.getVetClinicName() != null ? rec.getVetClinicName() : "Clinic"),
                    "Health",
                    new Date(rec.getDateAdministered()),
                    true
            ));
            if (rec.getNextDueDate() > 0) {
                masterList.add(new EventItem(
                        rec.getId() + 10000,
                        "Vaccine Due: " + rec.getVaccineName(),
                        "Upcoming vaccination",
                        "Health",
                        new Date(rec.getNextDueDate()),
                        false
                ));
            }
        }

        // --- B. VET VISITS ---
        for (VetVisitRecord rec : vetList) {
            masterList.add(new EventItem(
                    rec.getId(),
                    "Vet Visit: " + rec.getVetName(),
                    "Reason: " + rec.getReasonForVisit(),
                    "Health",
                    new Date(rec.getVisitDate()),
                    true
            ));
        }

        // --- C. MEDICATIONS (Daily Expansion) ---
        for (MedicationRecord rec : medicationList) {
            long start = rec.getStartDate();
            long end = rec.getEndDate();
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(start);

            // Normalize time to start of day
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);

            int count = 0;
            // Limit loop to avoid infinite loop (max 365 days)
            while (calendar.getTimeInMillis() <= end && count < 365) {
                boolean isCompleted = calendar.getTimeInMillis() < System.currentTimeMillis();
                masterList.add(new EventItem(
                        rec.getId() + (count * 100000),
                        "Meds: " + rec.getMedicineName(),
                        rec.getDosage() + " - " + rec.getFrequency(),
                        "Medication",
                        new Date(calendar.getTimeInMillis()),
                        isCompleted
                ));
                calendar.add(Calendar.DAY_OF_MONTH, 1);
                count++;
            }
        }

        // --- D. WEIGHT RECORDS (UPDATED) ---
        for (WeightRecord rec : weightList) {
            masterList.add(new EventItem(
                    rec.getId(),
                    "Weight Log",
                    // Fixed: used getWeightValue() and getUnit()
                    "Measured: " + rec.getWeightValue() + " " + rec.getUnit(),
                    "Routine",
                    new Date(rec.getDate()),
                    true
            ));
        }

        // --- E. SYMPTOMS (UPDATED) ---
        for (SymptomRecord rec : symptomList) {
            masterList.add(new EventItem(
                    rec.getId(),
                    // Fixed: used getSymptom()
                    "Symptom: " + rec.getSymptom(),
                    // Fixed: used getDuration() and getObservationNote()
                    "Duration: " + rec.getDuration() + "\nNote: " + rec.getObservationNote(),
                    "Health",
                    new Date(rec.getDateTime()),
                    true
            ));
        }

        aggregatedEvents.setValue(masterList);
    }
}