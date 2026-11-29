package fr.cours.troc.item;

// Objet de requête de POST et PUT /items : ce que le client a le droit de choisir (pas l'id).
public record ItemRequest(String name, int quantity, Long ownerId) {
}
