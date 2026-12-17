package org.springframework.samples.petclinic.owner;

import org.springframework.data.repository.Repository;
import java.util.List;

public interface ContactRepository extends Repository<Contact, Integer> {
	List<Contact> findByOwnerId(Integer ownerId);
	Contact save(Contact contact);
	void delete(Contact contact);
}
