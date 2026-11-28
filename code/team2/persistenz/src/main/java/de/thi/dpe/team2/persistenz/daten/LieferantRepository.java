// Verantwortlich: Erion Kelmendi
package de.thi.dpe.team2.persistenz.daten;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class LieferantRepository implements PanacheRepositoryBase<Lieferant, String> {
}
