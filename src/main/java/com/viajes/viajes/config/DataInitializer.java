package com.viajes.viajes.config;

import com.viajes.viajes.model.Role;
import com.viajes.viajes.model.User;
import com.viajes.viajes.model.CustomDescription;
import com.viajes.viajes.repository.UserRepository;
import com.viajes.viajes.repository.CustomDescriptionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomDescriptionRepository customDescriptionRepository;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder, CustomDescriptionRepository customDescriptionRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.customDescriptionRepository = customDescriptionRepository;
    }

    @Override
    public void run(String... args) throws Exception {

        String adminEmail = "admin@gmail.com";
        Optional<User> adminOptional = userRepository.findByEmail(adminEmail);

        if (adminOptional.isEmpty()) {
            User admin = new User();
            admin.setNombre("David (Capitán)");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode("123456789"));
            admin.setRole(Role.ROLE_ADMIN);
            admin.setDescripcion(
                    "Máster Mariner & Líder de Expediciones. Más de 30 años navegando las aguas más traicioneras del planeta.");
            admin.setFoto("/images/2969933.png");

            userRepository.save(admin);
            System.out.println("Admin user created automatically.");
        }

        String userEmail = "user@gmail.com";
        Optional<User> userOptional = userRepository.findByEmail(userEmail);

        if (userOptional.isEmpty()) {
            User user = new User();
            user.setNombre("pg");
            user.setEmail(userEmail);
            user.setPassword(passwordEncoder.encode("123456789"));
            user.setRole(Role.ROLE_USER);
            user.setDescripcion(
                    "Tripulante experto en la expedición El Loco David.");
            user.setFoto("/images/2969933.png");

            userRepository.save(user);
            System.out.println("User user created automatically.");
        }

        String secondAdminEmail = "jesusadmin@gmail.com";
        Optional<User> secondAdminOptional = userRepository.findByEmail(secondAdminEmail);

        if (secondAdminOptional.isEmpty()) {
            User admin2 = new User();
            admin2.setNombre("Jesus (Admin)");
            admin2.setEmail(secondAdminEmail);
            admin2.setPassword(passwordEncoder.encode("123456789"));
            admin2.setRole(Role.ROLE_ADMIN);
            admin2.setDescripcion("Administrador y co-capitán de la plataforma de expedición El Loco David.");
            admin2.setFoto("/images/2969933.png");

            userRepository.save(admin2);
            System.out.println("Secondary admin user created automatically.");
        }

        initializeCustomDescriptions();
    }

    private void initializeCustomDescriptions() {
        if (customDescriptionRepository.count() == 0) {
            // Seccion: Sobre Nosotros
            createDesc("about-p1-1", "Sobre Nosotros", "¿Qué es El Loco David? - Párrafo 1",
                "El Loco David es el velero en el que vivo y que preparo para una expedición al Ártico. Hay días en que planeo una travesía oceánica y otros en que levanto el piso de la cabina para seguir el recorrido de una manguera de agua.",
                "El Loco David is the sailing yacht I live on and am preparing for an Arctic expedition. Some days I plan an ocean crossing. Other days I lift the floorboards to trace a water line.",
                "El Loco David er seilbåten jeg bor på og gjør klar for en ekspedisjon til Arktis. Den ene dagen planlegger jeg en havkryssing. Den neste løfter jeg dørken for å finne ut hvor en vannslange går.");
            createDesc("about-p1-2", "Sobre Nosotros", "¿Qué es El Loco David? - Párrafo 2",
                "En la bitácora comparto lo que sale bien, lo que sale mal y lo que aprendo en el camino.",
                "In the logbook, I share what goes well, what goes wrong and what I learn along the way.",
                "I loggboka deler jeg det som går bra, det som går galt, og det jeg lærer underveis.");

            createDesc("about-p2-1", "Sobre Nosotros", "Cómo empezó esta historia - Párrafo 1",
                "Soy Alberto Sierra. Nací en Fusagasugá, Colombia, y hoy vivo a bordo de un velero en Noruega.",
                "My name is Alberto Sierra. I was born in Fusagasugá, Colombia, and today I live aboard a sailing yacht in Norway.",
                "Jeg heter Alberto Sierra. Jeg ble født i Fusagasugá i Colombia og bor i dag om bord på en seilbåt i Norge.");
            createDesc("about-p2-2", "Sobre Nosotros", "Cómo empezó esta historia - Párrafo 2",
                "Ya había cruzado el Atlántico en buques mercantes y en velero. Quería volver a navegar en alta mar, esta vez como capitán de mi propio barco. Así empezó el trabajo a bordo de El Loco David.",
                "I’d crossed the Atlantic on merchant ships and under sail. I wanted to head out to sea again, this time as skipper of my own boat. That’s how the work on El Loco David began.",
                "Jeg hadde krysset Atlanterhavet både på handelsskip og under seil. Nå ville jeg ut på havet igjen, denne gangen som skipper på egen båt. Slik begynte arbeidet med El Loco David.");

            createDesc("about-p3-1", "Sobre Nosotros", "Rumbo al Paso del Noroeste - Párrafo 1",
                "Todavía no sé qué puertos visitaré dentro de cinco años. Mi sueño es llegar a Groenlandia y, desde allí, intentar navegar hacia el oeste por el Ártico canadiense rumbo a Alaska.",
                "I don’t yet know which ports I’ll visit five years from now. My dream is to reach Greenland and then try to sail west through the Canadian Arctic towards Alaska.",
                "Jeg vet ennå ikke hvilke havner jeg vil besøke om fem år. Drømmen er å nå Grønland og derfra forsøke å seile vestover gjennom det kanadiske Arktis mot Alaska.");
            createDesc("about-p3-2", "Sobre Nosotros", "Rumbo al Paso del Noroeste - Párrafo 2",
                "El viaje empieza mucho antes de soltar las amarras.",
                "The voyage begins long before we cast off.",
                "Reisen begynner lenge før vi kaster loss.");

            // Seccion: Bitacora
            createDesc("logbook-subtitle", "Bitácora", "Subtítulo de Bitácora",
                "Reportes y memorias directas desde el Círculo Polar Ártico.",
                "Direct reports and memories from the Arctic Circle.",
                "Direkte rapporter og minner fra polarsirkelen.");

            // Seccion: Inicio
            createDesc("hero-subtitle", "Inicio", "Subtítulo de la sección Hero",
                "Un sueño no tiene fecha de vencimiento.",
                "A dream has no expiry date.",
                "En drøm har ingen utløpsdato.");
            createDesc("story-h3", "Inicio", "Nombre del Navío",
                "EL LOCO DAVID",
                "EL LOCO DAVID",
                "EL LOCO DAVID");
            createDesc("story-specs", "Inicio", "Especificaciones del Navío",
                "Motiva 49 · Velero oceánico con casco de acero · Diseño danés · 1996 · Bandera noruega",
                "Motiva 49 · Steel-hulled ocean-going yacht · Danish design · 1996 · Norwegian flag",
                "Motiva 49 · Havgående seilbåt med stålskrog · Dansk design · 1996 · Norsk flagg");
            createDesc("story-p1", "Inicio", "Historia del navío - Párrafo 1",
                "Estamos preparando a El Loco David para navegar en alta mar. Revisamos la jarcia, probamos los equipos y adaptamos el velero para las largas travesías en aguas del norte.",
                "We’re getting El Loco David ready for ocean sailing. We’re inspecting the rigging, testing the equipment and adapting the yacht for long passages in northern waters.",
                "Før vi legger ut på havet, går vi gjennom riggen, tester utstyret og gjør El Loco David klar for lange etapper i nord.");
            createDesc("story-p2", "Inicio", "Historia del navío - Párrafo 2",
                "También estamos explorando la posibilidad de contribuir a la investigación mediante la recolección de datos ambientales en el Ártico.",
                "We’re also exploring ways to contribute to research by collecting environmental data in the Arctic.",
                "Vi undersøker også muligheten for å bidra til forskning ved å samle inn miljødata i Arktis.");
            createDesc("story-p3", "Inicio", "Historia del navío - Párrafo 3",
                "El Loco David es nuestro hogar y nuestro lugar de trabajo. A bordo trazamos la ruta, hacemos reparaciones y documentamos el viaje.",
                "El Loco David is both our home and our workplace. This is where we plan our route, make repairs and document the voyage.",
                "El Loco David er både hjemmet vårt og arbeidsplassen vår. Her planlegger vi ruta, utfører reparasjoner og dokumenterer reisen.");
            createDesc("story-quote", "Inicio", "Cierre del navío",
                "El velero no es el destino. Es lo que hace posible el viaje.",
                "The boat is not the destination. It makes the journey possible.",
                "Båten er ikke målet. Den er det som gjør reisen mulig.");
            createDesc("cap-title", "Inicio", "Nombre del Capitán",
                "ALBERTO SIERRA",
                "ALBERTO SIERRA",
                "ALBERTO SIERRA");
            createDesc("cap-role", "Inicio", "Rol del Capitán",
                "Capitán y líder de la expedición",
                "Captain and expedition leader",
                "Kaptein og ekspedisjonsleder");
            createDesc("cap-p1", "Inicio", "Capitán - Párrafo 1",
                "Alberto Sierra es colombiano y noruego. El mar forma parte de su vida desde hace casi cinco décadas.",
                "Alberto Sierra is Colombian and Norwegian. The sea has been part of his life for nearly five decades.",
                "Alberto Sierra er colombianer og nordmann. Havet har vært en del av livet hans i snart femti år.");
            createDesc("cap-p2", "Inicio", "Capitán - Párrafo 2",
                "Desde febrero de 1977 hasta finales de febrero de 1979 prestó servicio en la Infantería de Marina de Colombia. De 1981 a 1984 navegó en la marina mercante internacional.",
                "He served in the Colombian Marine Corps from February 1977 through the end of February 1979. From 1981 to 1984, he sailed in the international merchant fleet.",
                "Fra februar 1977 til og med februar 1979 tjenestegjorde han i det colombianske marineinfanteriet. Fra 1981 til 1984 seilte han i den internasjonale handelsflåten.");
            createDesc("cap-p3", "Inicio", "Capitán - Párrafo 3",
                "Alberto ha cruzado el Atlántico nueve veces a bordo de otras embarcaciones, ocho en buques mercantes y una en velero. También ha cruzado el Pacífico dos veces y tiene muchos años de experiencia en navegación a vela y regatas en aguas europeas.",
                "Alberto crossed the Atlantic nine times on other vessels, eight times on merchant ships and once under sail. He has also crossed the Pacific twice and has many years of experience cruising and racing in European waters.",
                "Alberto har krysset Atlanterhavet ni ganger på andre fartøy, åtte i handelsflåten og én under seil. Han har også krysset Stillehavet to ganger. I europeiske farvann har han mange års erfaring med både turseiling og regattaer.");
            createDesc("cap-p4", "Inicio", "Capitán - Párrafo 4",
                "Como capitán de El Loco David, hoy dirige los preparativos de una expedición que une a sus dos países, Colombia y Noruega.",
                "As captain of El Loco David, he now leads preparations for an expedition that brings together his two home countries, Colombia and Norway.",
                "Som kaptein på El Loco David leder han nå forberedelsene til en ekspedisjon som knytter sammen de to hjemlandene hans, Colombia og Norge.");
            createDesc("cap-p5", "Inicio", "Capitán - Párrafo 5",
                "El plan es navegar hasta Groenlandia y continuar hacia el Ártico canadiense. Desde allí, Alberto intentará atravesar el Paso del Noroeste de este a oeste antes de poner rumbo a Alaska.",
                "The plan is to sail to Greenland and on into the Canadian Arctic. From there, Alberto will attempt to sail through the Northwest Passage from east to west before setting course for Alaska.",
                "Planen er å seile til Grønland og videre inn i det kanadiske Arktis. Der vil Alberto forsøke å seile gjennom Nordvestpassasjen fra øst til vest før han setter kursen mot Alaska.");
            createDesc("cap-lema", "Inicio", "Capitán - Lema",
                "Dos países. Una vida ligada al mar. Una expedición.",
                "Two countries. One life shaped by the sea. One expedition.",
                "To land. Ett liv knyttet til havet. Én ekspedisjon.");

            // Seccion: Donaciones
            createDesc("donar-desc", "Donaciones", "Descripción de Donaciones",
                "Tu aporte nos ayuda a mantener a El Loco David, mejorar los equipos de seguridad y documentar el viaje, desde los primeros preparativos en puerto hasta la vida en alta mar.",
                "Your contribution helps us maintain El Loco David, upgrade safety equipment and document the voyage, from the first preparations in port to life at sea.",
                "Bidraget ditt hjelper oss med å vedlikeholde El Loco David, oppgradere sikkerhetsutstyret og dokumentere reisen fra de første forberedelsene i havn til livet på havet.");

            System.out.println("Default custom descriptions initialized.");
        } else {
            customDescriptionRepository.findById("story-p1").ifPresent(desc -> {
                String newEs = "Estamos preparando a El Loco David para navegar en alta mar. Revisamos la jarcia, probamos los equipos y adaptamos el velero para las largas travesías en aguas del norte.";
                String currentEs = desc.getDescripcionEs() != null ? desc.getDescripcionEs() : "";
                boolean isLegacy = !newEs.equals(currentEs) && (
                        currentEs.contains("1996")
                        || currentEs.contains("El corazón del proyecto")
                        || currentEs.contains("El corazón de nuestra expedición")
                        || currentEs.contains("construido en Dinamarca")
                        || currentEs.contains("Motiva 49 de diseño danés"));
                if (isLegacy) {
                    desc.setDescripcionEs(newEs);
                    desc.setDescripcionEn("We’re getting El Loco David ready for ocean sailing. We’re inspecting the rigging, testing the equipment and adapting the yacht for long passages in northern waters.");
                    desc.setDescripcionNo("Før vi legger ut på havet, går vi gjennom riggen, tester utstyret og gjør El Loco David klar for lange etapper i nord.");
                    customDescriptionRepository.save(desc);
                }
            });
        }
    }

    private void createDesc(String id, String seccion, String label, String es, String en, String no) {
        CustomDescription desc = new CustomDescription();
        desc.setId(id);
        desc.setSeccion(seccion);
        desc.setLabel(label);
        desc.setDescripcionEs(es);
        desc.setDescripcionEn(en);
        desc.setDescripcionNo(no);
        customDescriptionRepository.save(desc);
    }
}
