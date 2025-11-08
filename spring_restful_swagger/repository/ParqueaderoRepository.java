package co.edu.usco.pw.spring_restful_swagger.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import co.edu.usco.pw.spring_restful_swagger.model.Parqueadero;

@Repository
public interface ParqueaderoRepository extends JpaRepository<Parqueadero, Long> {

}
