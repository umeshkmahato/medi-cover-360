package com.medicover360.service;

import com.medicover360.domain.Company;
import com.medicover360.domain.Doctor;
import com.medicover360.domain.Role;
import com.medicover360.domain.RoleName;
import com.medicover360.domain.User;
import com.medicover360.dto.AuthDtos;
import com.medicover360.exception.ApiException;
import com.medicover360.repository.CompanyRepository;
import com.medicover360.repository.DoctorRepository;
import com.medicover360.repository.RoleRepository;
import com.medicover360.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    public Doctor create(AuthDtos.CreateDoctorRequest req) {
        Role role = roleRepository.findByName(RoleName.DOCTOR).orElseThrow(() -> new ApiException("Role not seeded"));

        User user = new User();
        user.setRole(role);
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setPhone(req.getPhone());

        if (req.getCompanyId() != null) {
            Company company = companyRepository.findById(req.getCompanyId()).orElseThrow(() -> new ApiException("Company not found"));
            user.setCompany(company);
        }

        user = userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setCompany(user.getCompany());
        doctor.setHospitalName(req.getHospitalName());
        doctor.setLicenseNumber(req.getLicenseNumber());
        return doctorRepository.save(doctor);
    }

    public List<Doctor> list() {
        return doctorRepository.findAll();
    }
}

