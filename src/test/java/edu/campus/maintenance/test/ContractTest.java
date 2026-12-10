package edu.campus.maintenance.test;

import edu.campus.maintenance.domain.*;
import java.lang.reflect.Modifier;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

final class ContractTest {
    static void run() throws Exception {
        Checks.check(Modifier.isAbstract(User.class.getModifiers()), "User is abstract");
        Checks.check(Student.class.getSuperclass() == User.class, "Student inherits User");
        Checks.check(Administrator.class.getSuperclass() == User.class, "Administrator inherits User");
        for (String field : List.of("userId", "username", "password", "name", "phone"))
            field(User.class, field, String.class);
        field(Student.class, "studentId", String.class);
        field(Administrator.class, "adminId", String.class);
        for (String field : List.of("equipmentId", "equipmentName", "equipmentType", "location"))
            field(Equipment.class, field, String.class);
        for (String field : List.of("requestId", "issueCategory", "description", "contactInfo", "photoPath",
                "repairStatus"))
            field(MaintenanceRequest.class, field, String.class);
        field(MaintenanceRequest.class, "requestDate", LocalDateTime.class);
        field(MaintenanceRequest.class, "student", Student.class);
        field(MaintenanceRequest.class, "equipment", Equipment.class);
        Checks.throwsType(RuntimeException.class, () -> {
            try {
                MaintenanceRequest.class.getDeclaredField("location");
            } catch (NoSuchFieldException ex) {
                throw new RuntimeException(ex);
            }
        }, "request does not duplicate location");
        method(User.class, "login", Boolean.class, false, String.class, String.class);
        method(User.class, "logout", void.class, false);
        method(User.class, "getName", String.class, false);
        method(User.class, "getPhone", String.class, false);
        method(Student.class, "getStudentId", String.class, false);
        method(Student.class, "submitRequest", MaintenanceRequest.class, false,
                Equipment.class, String.class, String.class, String.class, String.class, Boolean.class);
        method(Student.class, "cancelDraft", void.class, false);
        method(Administrator.class, "receiveNotification", void.class, false, MaintenanceRequest.class);
        method(Administrator.class, "getNotifications", List.class, false);
        method(Administrator.class, "viewPendingRequests", List.class, false);
        method(Equipment.class, "queryEquipment", List.class, true, String.class);
        for (String name : List.of("getEquipmentId", "getEquipmentName", "getEquipmentType", "getLocation"))
            method(Equipment.class, name, String.class, false);
        String queryType = Equipment.class.getMethod("queryEquipment", String.class).getGenericReturnType()
                .getTypeName();
        Checks.check(queryType.equals("java.util.List<edu.campus.maintenance.domain.Equipment>"),
                "queryEquipment returns List<Equipment>");
        method(edu.campus.maintenance.application.SessionContext.class, "login", java.util.Optional.class, false,
                String.class, String.class);
        method(edu.campus.maintenance.application.SessionContext.class, "currentUser", User.class, false);
        method(edu.campus.maintenance.application.SessionContext.class, "logout", void.class, false);
        method(MaintenanceRequest.class, "validateRequiredFields", Boolean.class, false);
        method(MaintenanceRequest.class, "validatePhoto", Boolean.class, true, String.class);
        method(MaintenanceRequest.class, "checkDuplicateRequest", Boolean.class, true, Equipment.class);
        method(MaintenanceRequest.class, "getOpenRequestSummaries", List.class, true, Equipment.class);
        String generic = MaintenanceRequest.class.getMethod("getOpenRequestSummaries", Equipment.class)
                .getGenericReturnType().getTypeName();
        Checks.check(generic.equals("java.util.List<java.util.Map<java.lang.String, java.lang.Object>>"),
                "summary generic contract");
        method(MaintenanceRequest.class, "createRequest", MaintenanceRequest.class, false);
        method(MaintenanceRequest.class, "generateRequestId", String.class, false);
        method(MaintenanceRequest.class, "initializeStatus", void.class, false);
        method(MaintenanceRequest.class, "notifyAdministrator", void.class, false);
        method(MaintenanceRequest.class, "getRequestId", String.class, false);
        method(MaintenanceRequest.class, "getRequestDate", LocalDateTime.class, false);
        method(MaintenanceRequest.class, "getRepairStatus", String.class, false);
    }

    private static void field(Class<?> type, String name, Class<?> valueType) throws Exception {
        var field = type.getDeclaredField(name);
        Checks.check(Modifier.isPrivate(field.getModifiers()), type.getSimpleName() + "." + name + " private");
        Checks.check(field.getType() == valueType, name + " field type");
    }

    private static void method(Class<?> type, String name, Class<?> result, boolean isStatic, Class<?>... args)
            throws Exception {
        var method = type.getDeclaredMethod(name, args);
        Checks.check(Modifier.isPublic(method.getModifiers()), name + " public");
        Checks.check(Modifier.isStatic(method.getModifiers()) == isStatic, name + " static contract");
        Checks.check(method.getReturnType() == result, name + " return type");
    }
}
