package com.sosi.treatments.config;
import com.sosi.treatments.entity.*;import com.sosi.treatments.repository.*;import org.springframework.boot.CommandLineRunner;import org.springframework.stereotype.Component;import org.springframework.transaction.annotation.Transactional;import java.time.*;
@Component
public class DataSeeder implements CommandLineRunner {
    private final MedicamentRepository medicaments;private final TraitementRepository traitements;private final RappelRepository rappels;
    public DataSeeder(MedicamentRepository medicaments,TraitementRepository traitements,RappelRepository rappels){this.medicaments=medicaments;this.traitements=traitements;this.rappels=rappels;}
    @Override @Transactional public void run(String... args){if(medicaments.count()>0||traitements.count()>0||rappels.count()>0)return;
        Medicament m1=medicament("Paracétamol","Antalgique et antipyrétique","500 mg","Comprimé","Antalgique");
        Medicament m2=medicament("Amoxicilline","Antibiotique","1 g","Gélule","Antibiotique");
        Medicament m3=medicament("Vitamine D","Supplément vitaminique","1000 UI","Gouttes","Vitamine");
        Traitement t1=traitement("user-1","medecin-1",m1,7,StatutTraitement.EN_COURS,"1 comprimé matin et soir");
        Traitement t2=traitement("user-2","medecin-2",m3,30,StatutTraitement.EN_COURS,"À prendre le matin");
        rappel(t1,LocalTime.of(8,0),"MON,TUE,WED,THU,FRI,SAT,SUN");rappel(t2,LocalTime.of(9,0),"MON,TUE,WED,THU,FRI,SAT,SUN");
    }
    private Medicament medicament(String n,String d,String dose,String forme,String cat){Medicament m=new Medicament();m.setNom(n);m.setDescription(d);m.setDosage(dose);m.setForme(forme);m.setCategorie(cat);return medicaments.save(m);}
    private Traitement traitement(String user,String doctor,Medicament m,int duration,StatutTraitement status,String instructions){Traitement t=new Traitement();t.setUserId(user);t.setMedecinId(doctor);t.setMedicament(m);t.setDateDebut(LocalDate.now());t.setDateFin(LocalDate.now().plusDays(duration-1));t.setQuantite(duration);t.setStatut(status);t.setInstructions(instructions);return traitements.save(t);}
    private void rappel(Traitement t,LocalTime time,String days){Rappel r=new Rappel();r.setTraitement(t);r.setHeurePrise(time);r.setJours(days);r.setActif(true);rappels.save(r);}
}
