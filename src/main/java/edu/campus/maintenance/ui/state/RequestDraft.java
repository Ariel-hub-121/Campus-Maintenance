package edu.campus.maintenance.ui.state;

import edu.campus.maintenance.domain.Equipment;
import edu.campus.maintenance.domain.Student;
import java.util.Objects;

/** UI-only data. No request ID/date/status; never part of the formal request collection. */
public final class RequestDraft {
    private Equipment equipment;
    private String category = "";
    private String description = "";
    private String contactInfo = "";
    private String photoPath = "";
    private boolean allowDuplicate;

    public void begin(Student student) { clear(); contactInfo = student.getPhone(); }
    public void clear() {
        equipment = null; category = ""; description = ""; contactInfo = ""; photoPath = "";
        allowDuplicate = false;
    }
    public Equipment equipment() { return equipment; }
    public String category() { return category; }
    public String description() { return description; }
    public String contactInfo() { return contactInfo; }
    public String photoPath() { return photoPath; }
    public Boolean allowDuplicate() { return allowDuplicate; }
    public void setEquipment(Equipment value) {
        if (!Objects.equals(equipment, value)) resetDuplicateConsent();
        equipment = value;
    }
    public void setDetails(String category, String description, String contactInfo, String photoPath) {
        boolean changed = !Objects.equals(this.category, category)
                || !Objects.equals(this.description, description)
                || !Objects.equals(this.contactInfo, contactInfo)
                || !Objects.equals(this.photoPath, photoPath);
        this.category = category; this.description = description;
        this.contactInfo = contactInfo; this.photoPath = photoPath;
        if (changed) resetDuplicateConsent();
    }
    public void resetDuplicateConsent() { allowDuplicate = false; }
    public void confirmCurrentDuplicate() { allowDuplicate = true; }
}
