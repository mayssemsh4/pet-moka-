package tn.petconnect.veterinary;
import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.*;
import java.time.*;
@SpringBootTest(properties={"eureka.client.enabled=false","spring.datasource.url=${TEST_DB_URL:jdbc:h2:mem:pettest;MODE=MySQL;DB_CLOSE_DELAY=-1}","spring.datasource.username=${TEST_DB_USER:sa}","spring.datasource.password=${TEST_DB_PASSWORD:}","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc @ActiveProfiles("demo")
class VeterinaryIntegrationTest {
 @Autowired MockMvc mock; @Autowired ObjectMapper json;
 static final String PASS="PetConnect-demo-2026";
 String slotBody(Long id){return "{\"disponibiliteId\":"+id+",\"animalId\":\"test-animal\",\"nomAnimal\":\"Test\",\"motif\":\"Bilan\"}";}
 JsonNode read(MvcResult r)throws Exception{return json.readTree(r.getResponse().getContentAsString());}
 long slot(String date)throws Exception{return read(mock.perform(get("/api/veterinaires/1/disponibilites").param("date",date).with(httpBasic("owner1",PASS))).andExpect(status().isOk()).andReturn()).get(0).get("id").asLong();}
 long create(String user,long id)throws Exception{return read(mock.perform(post("/api/rendez-vous").with(httpBasic(user,PASS)).contentType("application/json").content(slotBody(id))).andExpect(status().isCreated()).andReturn()).get("id").asLong();}
 String future(int offset){return LocalDate.now(ZoneId.of("Africa/Tunis")).plusDays(offset).toString();}
 @Test void actuatorIsScoped()throws Exception{
 mock.perform(get("/actuator/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
 mock.perform(get("/actuator/info").with(httpBasic("admin",PASS))).andExpect(status().isOk()).andExpect(jsonPath("$.app.name").value("Veterinary Service"));
 mock.perform(get("/actuator/metrics").with(httpBasic("owner1",PASS))).andExpect(status().isForbidden());
 mock.perform(get("/actuator/metrics").with(httpBasic("admin",PASS))).andExpect(status().isOk());
 }
 @Test void searchAndSecurity()throws Exception{
 mock.perform(get("/api/veterinaires")).andExpect(status().isUnauthorized());
 mock.perform(get("/api/veterinaires").with(httpBasic("owner1",PASS)).param("ville","Tunis")).andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(2));
 mock.perform(post("/api/veterinaires").with(httpBasic("owner1",PASS)).contentType("application/json").content("{\"nom\":\"A\",\"specialite\":\"B\",\"telephone\":\"C\",\"adresse\":\"D\",\"compteId\":\"E\"}")).andExpect(status().isForbidden());
 }
 @Test void doubleBooking()throws Exception{long id=slot(future(1));var pool=Executors.newFixedThreadPool(2);var gate=new CountDownLatch(1);try{Callable<Integer> task=()->{gate.await();return mock.perform(post("/api/rendez-vous").with(httpBasic(Thread.currentThread().getId()%2==0?"owner1":"owner2",PASS)).contentType("application/json").content(slotBody(id))).andReturn().getResponse().getStatus();};var a=pool.submit(task);var b=pool.submit(task);gate.countDown();var result=java.util.List.of(a.get(30,TimeUnit.SECONDS),b.get(30,TimeUnit.SECONDS));assertTrue(result.contains(201)&&result.contains(409),result.toString());}finally{pool.shutdownNow();}}
 @Test void lifecycleAndAccess()throws Exception{long id=slot(future(2));long r=create("owner1",id);mock.perform(get("/api/rendez-vous/"+r).with(httpBasic("owner2",PASS))).andExpect(status().isForbidden());mock.perform(patch("/api/rendez-vous/"+r+"/confirmer").with(httpBasic("owner1",PASS))).andExpect(status().isForbidden());mock.perform(patch("/api/rendez-vous/"+r+"/confirmer").with(httpBasic("secretary",PASS))).andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("CONFIRME"));mock.perform(patch("/api/rendez-vous/"+r+"/annuler").with(httpBasic("owner1",PASS))).andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("ANNULE"));mock.perform(patch("/api/rendez-vous/"+r+"/confirmer").with(httpBasic("secretary",PASS))).andExpect(status().isConflict());create("owner2",id);}
 @Test void reschedule()throws Exception{long old=slot(future(3)),target=slot(future(4));long first=create("owner1",old),second=create("owner2",target);String body="{\"disponibiliteId\":"+target+"}";mock.perform(patch("/api/rendez-vous/"+first+"/reporter").with(httpBasic("owner1",PASS)).contentType("application/json").content(body)).andExpect(status().isConflict());mock.perform(get("/api/rendez-vous/"+first).with(httpBasic("owner1",PASS))).andExpect(jsonPath("$.disponibiliteId").value(old));mock.perform(patch("/api/rendez-vous/"+second+"/annuler").with(httpBasic("owner2",PASS))).andExpect(status().isOk());mock.perform(patch("/api/rendez-vous/"+first+"/reporter").with(httpBasic("owner1",PASS)).contentType("application/json").content(body)).andExpect(status().isOk()).andExpect(jsonPath("$.disponibiliteId").value(target));}
 @Test void slotValidation()throws Exception{String d=future(5);mock.perform(post("/api/veterinaires/1/disponibilites").with(httpBasic("vet1",PASS)).contentType("application/json").content("{\"date\":\""+d+"\",\"heureDebut\":\"10:00\",\"heureFin\":\"09:00\"}")).andExpect(status().isBadRequest());mock.perform(post("/api/veterinaires/1/disponibilites").with(httpBasic("vet1",PASS)).contentType("application/json").content("{\"date\":\""+d+"\",\"heureDebut\":\"09:10\",\"heureFin\":\"09:25\"}")).andExpect(status().isConflict());}
 @Test void historyIsScoped()throws Exception{var r=read(mock.perform(get("/api/historique-medical").with(httpBasic("owner1",PASS))).andExpect(status().isOk()).andReturn());assertTrue(r.size()>0);for(JsonNode c:r)assertEquals("owner1",c.get("rendezVous").get("utilisateurId").asText());long id=r.get(0).get("id").asLong();mock.perform(get("/api/consultations/"+id).with(httpBasic("owner2",PASS))).andExpect(status().isForbidden());mock.perform(get("/api/consultations/"+id).with(httpBasic("admin",PASS))).andExpect(status().isForbidden());}
 @Test void consultationCompletes()throws Exception{var data=read(mock.perform(get("/api/rendez-vous/mine").with(httpBasic("vet1",PASS))).andReturn());long id=0;for(var r:data)if(r.get("statut").asText().equals("CONFIRME")&&r.get("dateHeure").asText().startsWith(future(-1)))id=r.get("id").asLong();assertNotEquals(0,id);String body="{\"diagnostic\":\"Test fictif\",\"traitement\":\"Test fictif\",\"observations\":\"Test\",\"prix\":50.000}";mock.perform(post("/api/rendez-vous/"+id+"/consultation").with(httpBasic("vet1",PASS)).contentType("application/json").content(body)).andExpect(status().isCreated()).andExpect(jsonPath("$.rendezVous.statut").value("TERMINE"));mock.perform(post("/api/rendez-vous/"+id+"/consultation").with(httpBasic("vet1",PASS)).contentType("application/json").content(body)).andExpect(status().isConflict());}
 @Test void veterinarianCrud()throws Exception{
 String body="{\"nom\":\"Dr. Test CRUD\",\"specialite\":\"Médecine générale\",\"telephone\":\"Fictif\",\"adresse\":\"TestVille\",\"compteId\":\"vet-test\"}";
 long id=read(mock.perform(post("/api/veterinaires").with(httpBasic("admin",PASS)).contentType("application/json").content(body)).andExpect(status().isCreated()).andReturn()).get("id").asLong();
 mock.perform(put("/api/veterinaires/"+id).with(httpBasic("admin",PASS)).contentType("application/json").content(body.replace("Test CRUD","Test Modifie"))).andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("Dr. Test Modifie"));
 mock.perform(delete("/api/veterinaires/"+id).with(httpBasic("owner1",PASS))).andExpect(status().isForbidden());
 mock.perform(delete("/api/veterinaires/"+id).with(httpBasic("admin",PASS))).andExpect(status().isNoContent());
 mock.perform(get("/api/veterinaires/"+id).with(httpBasic("admin",PASS))).andExpect(status().isNotFound());
 mock.perform(delete("/api/veterinaires/1").with(httpBasic("admin",PASS))).andExpect(status().isConflict());
 mock.perform(get("/api/veterinaires").with(httpBasic("owner1",PASS)).param("ville","TestVille")).andExpect(jsonPath("$.content.length()").value(0));
 }
 @Test void availabilityCrud()throws Exception{
 String body="{\"date\":\""+future(10)+"\",\"heureDebut\":\"15:00\",\"heureFin\":\"15:30\"}";
 long id=read(mock.perform(post("/api/veterinaires/1/disponibilites").with(httpBasic("vet1",PASS)).contentType("application/json").content(body)).andExpect(status().isCreated()).andReturn()).get("id").asLong();
 mock.perform(put("/api/disponibilites/"+id).with(httpBasic("vet2",PASS)).contentType("application/json").content(body)).andExpect(status().isForbidden());
 mock.perform(put("/api/disponibilites/"+id).with(httpBasic("vet1",PASS)).contentType("application/json").content(body.replace("15:00","16:00").replace("15:30","16:30"))).andExpect(status().isOk()).andExpect(jsonPath("$.heureDebut").value("16:00:00"));
 mock.perform(delete("/api/disponibilites/"+id).with(httpBasic("vet1",PASS))).andExpect(status().isNoContent());
 }

 @Test void secretaryWorkflowAndStats()throws Exception{
  long r=create("owner1",slot(future(5)));
  mock.perform(patch("/api/rendez-vous/"+r+"/confirmer").with(httpBasic("vet1",PASS))).andExpect(status().isForbidden());
  mock.perform(get("/api/rendez-vous/"+r).with(httpBasic("vet1",PASS))).andExpect(status().isForbidden());
  mock.perform(patch("/api/rendez-vous/"+r+"/confirmer").with(httpBasic("secretary",PASS))).andExpect(status().isOk());
  mock.perform(get("/api/rendez-vous/"+r).with(httpBasic("vet1",PASS))).andExpect(status().isOk());
  mock.perform(post("/api/planning/envoyer").with(httpBasic("secretary",PASS)).contentType("application/json").content("{\"veterinaireId\":1,\"date\":\""+future(5)+"\"}")).andExpect(status().isOk());
  mock.perform(get("/api/rendez-vous/"+r).with(httpBasic("vet1",PASS))).andExpect(jsonPath("$.planningEnvoyeLe").isNotEmpty());
  mock.perform(get("/api/historique-medical").with(httpBasic("secretary",PASS))).andExpect(status().isForbidden());
  mock.perform(get("/api/admin/statistiques").with(httpBasic("owner1",PASS))).andExpect(status().isForbidden());
  mock.perform(get("/api/admin/statistiques").with(httpBasic("admin",PASS))).andExpect(status().isOk());
 }
}
