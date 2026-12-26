                      boolean urgent, boolean notif, String motif, int ilYaHeures) {
        Reservation r = new Reservation();
        r.setDemandeur(u);
        r.setSalle(salles.findByNom(salle).orElseThrow());
        r.setDateDebut(d); r.setDateFin(f);
        r.setMatiere(matiere); r.setNiveau(niveau); r.setJustification(justification);
        r.setUrgent(urgent); r.setNotifierEtudiants(notif);
        r.setNbParticipants(nb); r.setType(type); r.setStatut(statut); r.setMotifRefus(motif);
        r.setObjet(ReservationService.libelle(type) + " — " + matiere + " (" + niveau + ")");
        r.setPriorite(ReservationService.priorite(type, urgent));
        r.setDateDemande(LocalDateTime.now().minusHours(ilYaHeures));
        reservations.save(r);
    }

    private void notif(Utilisateur u, String message) {
        Notification n = new Notification();
        n.setDestinataire(u);
        n.setMessage(message);
        notifications.save(n);
    }

    private void annonce(Utilisateur auteur, String groupe, String message) {
        List<Utilisateur> dest = users.findByRoleAndGroupe(Role.ETUDIANT, groupe);
        Annonce a = new Annonce();
        a.setAuteur(auteur); a.setGroupe(groupe); a.setMessage(message);
        a.setNbDestinataires(dest.size());
        a.setDateEnvoi(LocalDateTime.now().minusDays(1));
        annonces.save(a);
        dest.forEach(e -> notif(e, "Annonce de Pr. " + auteur.getNom() + " (" + groupe + ") : " + message));
    }

    private static LocalDate ouvre(LocalDate d) {
        return d.getDayOfWeek() == DayOfWeek.SUNDAY ? d.plusDays(1) : d;
    }
}
