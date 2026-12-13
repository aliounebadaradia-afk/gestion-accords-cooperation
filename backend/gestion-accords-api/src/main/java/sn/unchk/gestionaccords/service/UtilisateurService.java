
package sn.unchk.gestionaccords.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import sn.unchk.gestionaccords.entity.Utilisateur;
import sn.unchk.gestionaccords.repository.UtilisateurRepository;
import java.util.List;

@Service
public class UtilisateurService {
    private final UtilisateurRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository repository,
                              PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Utilisateur> obtenirTous() {
        return repository.findAll();
    }

    public Utilisateur obtenirParId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
    }

    public Utilisateur creer(Utilisateur utilisateur, String motDePasse) {
        if (repository.existsByEmail(utilisateur.getEmail())) {
            throw new RuntimeException("Cette adresse email existe déjà");
        }
        utilisateur.setMotDePasseHash(passwordEncoder.encode(motDePasse));
        return repository.save(utilisateur);
    }

    public Utilisateur modifier(Long id, Utilisateur donnees) {
        Utilisateur u = obtenirParId(id);
        u.setNomComplet(donnees.getNomComplet());
        u.setEmail(donnees.getEmail());
        u.setRole(donnees.getRole());
        u.setActif(donnees.getActif());
        return repository.save(u);
    }

    public void supprimer(Long id) {
        repository.delete(obtenirParId(id));
    }

    public Utilisateur rechercherParEmail(String email) {
        return repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
    }
}
