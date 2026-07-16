package com.jobhub.service;

import com.jobhub.model.Company;
import com.jobhub.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CompanyService {

    @Autowired
    private CompanyRepository companyRepository;

    public Company registerCompany(Company company) {
        company.setStatus("PENDING");
        return companyRepository.save(company);
    }

    public Company getCompany(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));
    }

    public Company updateCompany(Long id, Company details) {
        Company company = getCompany(id);
        company.setName(details.getName());
        company.setEmail(details.getEmail());
        company.setContactNumber(details.getContactNumber());
        company.setDescription(details.getDescription());
        company.setWebsite(details.getWebsite());
        company.setLocation(details.getLocation());
        if (details.getLogo() != null) {
            company.setLogo(details.getLogo());
        }
        return companyRepository.save(company);
    }

    public List<Company> getPendingCompanies() {
        return companyRepository.findByStatus("PENDING");
    }

    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    public Company approveCompany(Long id) {
        Company company = getCompany(id);
        company.setStatus("APPROVED");
        return companyRepository.save(company);
    }

    public Company rejectCompany(Long id) {
        Company company = getCompany(id);
        company.setStatus("REJECTED");
        return companyRepository.save(company);
    }
}
