package com.paysyslabstest.discountCalculationEngine.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.paysyslabstest.discountCalculationEngine.domain.model.CustomerModel;
import com.paysyslabstest.discountCalculationEngine.dtos.CustomerDto;
import com.paysyslabstest.discountCalculationEngine.repository.CustomerRepository;
import com.paysyslabstest.discountCalculationEngine.exception.ResourceNotFoundException;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public CustomerDto addCustomer(CustomerDto customerDto) {
        CustomerModel getCustomerByEmail = customerRepository.findByEmail(customerDto.getEmail());
        if (getCustomerByEmail != null) {
            throw new RuntimeException("Customer email already exist");
        }
        CustomerModel customer = new CustomerModel();
        customer.setName(customerDto.getName());
        customer.setEmail(customerDto.getEmail());
        customer.setCustomerTier(customerDto.getCustomerTier());
        CustomerModel savedCustomer = customerRepository.save(customer);
        CustomerDto savedCustomerDto = new CustomerDto();
        savedCustomerDto.setId(savedCustomer.getId());
        savedCustomerDto.setName(savedCustomer.getName());
        savedCustomerDto.setEmail(savedCustomer.getEmail());
        savedCustomerDto.setCustomerTier(savedCustomer.getCustomerTier());
        return savedCustomerDto;
    }

    public CustomerDto getCustomerById(Long id) {
        if (id == null) {
            throw new RuntimeException("Customer id is required");
        }
        CustomerModel customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        CustomerDto customerDto = new CustomerDto();
        customerDto.setId(customer.getId());
        customerDto.setName(customer.getName());
        customerDto.setEmail(customer.getEmail());
        customerDto.setCustomerTier(customer.getCustomerTier());
        return customerDto;
    }

    public void deleteCustomer(Long id) {
        if (id == null) {
            throw new RuntimeException("Customer id is required");
        }
        customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        customerRepository.deleteById(id);
    }

}
