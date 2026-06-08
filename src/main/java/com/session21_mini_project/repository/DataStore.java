package com.session21_mini_project.repository;

import com.session21_mini_project.model.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DataStore {
    public final List<User> users = new CopyOnWriteArrayList<>();
    public final List<Doctor> doctors = new CopyOnWriteArrayList<>();
    public final List<Patient> patients = new CopyOnWriteArrayList<>();
    public final List<Medicine> medicines = new CopyOnWriteArrayList<>();
    public final List<Appointment> appointments = new CopyOnWriteArrayList<>();
    public final List<Prescription> prescriptions = new CopyOnWriteArrayList<>();
    
    // Blacklist token
    public final Set<String> revokedTokens = ConcurrentHashMap.newKeySet();

    @PostConstruct
    public void init() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // Seed Users
        User adminUser = User.builder()
                .id(1L)
                .username("admin")
                .password(encoder.encode("admin123"))
                .fullName("Quản trị viên Eco-Health")
                .role(Role.ADMIN)
                .build();
                
        User doctorUser1 = User.builder()
                .id(2L)
                .username("doctor1")
                .password(encoder.encode("doc123"))
                .fullName("Bác sĩ Nguyễn Văn A")
                .role(Role.DOCTOR)
                .build();
                
        User doctorUser2 = User.builder()
                .id(3L)
                .username("doctor2")
                .password(encoder.encode("doc123"))
                .fullName("Bác sĩ Trần Thị B")
                .role(Role.DOCTOR)
                .build();
                
        User patientUser1 = User.builder()
                .id(4L)
                .username("patient1")
                .password(encoder.encode("pat123"))
                .fullName("Bệnh nhân Lê Văn C")
                .role(Role.PATIENT)
                .build();
                
        User patientUser2 = User.builder()
                .id(5L)
                .username("patient2")
                .password(encoder.encode("pat123"))
                .fullName("Bệnh nhân Phạm Thị D")
                .role(Role.PATIENT)
                .build();
                
        users.addAll(Arrays.asList(adminUser, doctorUser1, doctorUser2, patientUser1, patientUser2));
        
        // Seed Doctors
        doctors.add(Doctor.builder()
                .id(1L)
                .userId(2L)
                .fullName("Bác sĩ Nguyễn Văn A")
                .specialty("Nội tổng quát")
                .email("nva@ecohealth.vn")
                .phone("0901234567")
                .build());
                
        doctors.add(Doctor.builder()
                .id(2L)
                .userId(3L)
                .fullName("Bác sĩ Trần Thị B")
                .specialty("Nhi khoa")
                .email("ttb@ecohealth.vn")
                .phone("0907654321")
                .build());
                
        // Seed Patients
        patients.add(Patient.builder()
                .id(1L)
                .userId(4L)
                .fullName("Bệnh nhân Lê Văn C")
                .email("lvc@gmail.com")
                .phone("0912345678")
                .medicalHistory("Tăng huyết áp nhẹ")
                .build());
                
        patients.add(Patient.builder()
                .id(2L)
                .userId(5L)
                .fullName("Bệnh nhân Phạm Thị D")
                .email("ptd@gmail.com")
                .phone("0918765432")
                .medicalHistory("Dị ứng hải sản")
                .build());
                
        // Seed Medicines
        medicines.add(Medicine.builder().id(1L).code("MED001").name("Paracetamol 500mg").description("Thuốc giảm đau hạ sốt").price(1500.0).build());
        medicines.add(Medicine.builder().id(2L).code("MED002").name("Amoxicillin 500mg").description("Kháng sinh trị nhiễm khuẩn").price(3500.0).build());
        medicines.add(Medicine.builder().id(3L).code("MED003").name("Ibuprofen 400mg").description("Thuốc kháng viêm giảm đau").price(2500.0).build());
        medicines.add(Medicine.builder().id(4L).code("MED004").name("Cetirizine 10mg").description("Thuốc chống dị ứng").price(1200.0).build());
        medicines.add(Medicine.builder().id(5L).code("MED005").name("Loperamide 2mg").description("Thuốc điều trị tiêu chảy").price(800.0).build());
    }
}
