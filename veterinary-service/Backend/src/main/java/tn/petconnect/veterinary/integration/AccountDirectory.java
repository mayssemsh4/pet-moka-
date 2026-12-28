package tn.petconnect.veterinary.integration;


public interface AccountDirectory {
    void verifyOwner(String id);
    void verifyVeterinarian(String id);
}
