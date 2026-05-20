# Diagramme de classes simplifié

```text
Specialty
- id: Long
- name: String (unique)

Doctor
- id: Long
- firstName: String
- lastName: String
- phone: String
- specialty: Specialty (ManyToOne)

Appointment
- id: Long
- patientName: String
- patientPhone: String
- appointmentDate: LocalDateTime
- status: AppointmentStatus
- doctor: Doctor (ManyToOne)

AppointmentStatus
- SCHEDULED
- DONE
- CANCELLED

Relations:
Specialty 1 ---- * Doctor
Doctor 1 ---- * Appointment
```
