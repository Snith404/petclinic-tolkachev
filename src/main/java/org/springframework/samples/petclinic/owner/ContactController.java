package org.springframework.samples.petclinic.owner;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/owners/{ownerId}/contacts")
public class ContactController {

	private final OwnerRepository owners;
	private final ContactRepository contacts;

	public ContactController(OwnerRepository owners, ContactRepository contacts) {
		this.owners = owners;
		this.contacts = contacts;
	}

	@GetMapping("/new")
	public String initCreationForm(@PathVariable("ownerId") int ownerId, Model model) {
		Owner owner = this.owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));
		Contact contact = new Contact();
		contact.setOwner(owner);
		model.addAttribute("contact", contact);
		model.addAttribute("owner", owner);
		return "owners/createOrUpdateContactForm";
	}
	@GetMapping("/{contactId}/edit")
	public String initUpdateContactForm(@PathVariable("ownerId") int ownerId,
										@PathVariable("contactId") int contactId,
										Model model) {
		Owner owner = this.owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));
		Contact contact = owner.getContacts().stream()
			.filter(c -> c.getId().equals(contactId))
			.findFirst()
			.orElseThrow(() -> new IllegalArgumentException("Contact not found with id: " + contactId));

		model.addAttribute("contact", contact);
		model.addAttribute("owner", owner);
		return "owners/createOrUpdateContactForm";
	}

	@PostMapping("/save")
	public String processContactForm(@PathVariable("ownerId") int ownerId,
									 @Valid Contact contact, BindingResult result, Model model) {
		Owner owner = this.owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));

		if (result.hasErrors()) {
			model.addAttribute("owner", owner);
			return "owners/createOrUpdateContactForm";
		}

		if (contact.isPrimary()) {
			owner.getContacts().forEach(c -> c.setPrimary(false));
		}

		contact.setOwner(owner);
		if (contact.getId() == null) {
			owner.addContact(contact);
		}

		this.owners.save(owner);
		return "redirect:/owners/" + ownerId;
	}

	@PostMapping("/{contactId}/delete")
	public String deleteContact(@PathVariable("ownerId") int ownerId,
								@PathVariable("contactId") int contactId) {
		Owner owner = this.owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));

		owner.getContacts().stream()
			.filter(c -> c.getId().equals(contactId))
			.findFirst()
			.ifPresent(owner::removeContact);

		this.owners.save(owner);
		return "redirect:/owners/" + ownerId;
	}
}
