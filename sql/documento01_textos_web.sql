-- DOCUMENTO 01 (26.12.2026) - Textos web NO / EN / ES
-- NO EJECUTADO. Requiere revisión y aprobación antes de correr en producción.
-- La tabla custom_descriptions (editable desde /admin/descripciones) sobrescribe
-- cualquier clave de translations.js que exista en la base de datos.

-- 1) Inspeccionar qué filas existen actualmente:
SELECT id, seccion, label, descripcion_es, descripcion_en, descripcion_no
FROM custom_descriptions
WHERE id IN (
    'about-p1-1', 'about-p1-2', 'about-p1-3', 'about-p1-4',
    'about-p2-1', 'about-p2-2', 'about-p2-3', 'about-p2-4',
    'about-p3-1', 'about-p3-2', 'about-p3-3', 'about-p3-4', 'about-p3-5',
    'hero-subtitle', 'story-h3', 'story-specs',
    'story-p1', 'story-p2', 'story-p3', 'story-p4', 'story-p5', 'story-quote',
    'cap-title', 'cap-role', 'cap-p1', 'cap-p2', 'cap-p3', 'cap-p4', 'cap-p5', 'cap-lema',
    'donar-desc'
)
ORDER BY id;

-- 2) Actualizar filas existentes y eliminar claves obsoletas:
START TRANSACTION;

-- Inicio: Hero y velero
UPDATE custom_descriptions SET
    descripcion_es = 'Un sueño no tiene fecha de vencimiento.',
    descripcion_en = 'A dream has no expiry date.',
    descripcion_no = 'En drøm har ingen utløpsdato.'
WHERE id = 'hero-subtitle';

UPDATE custom_descriptions SET
    descripcion_es = 'Motiva 49 · Velero oceánico con casco de acero · Diseño danés · 1996 · Bandera noruega',
    descripcion_en = 'Motiva 49 · Steel-hulled ocean-going yacht · Danish design · 1996 · Norwegian flag',
    descripcion_no = 'Motiva 49 · Havgående seilbåt med stålskrog · Dansk design · 1996 · Norsk flagg'
WHERE id = 'story-specs';

UPDATE custom_descriptions SET
    descripcion_es = 'Estamos preparando a El Loco David para navegar en alta mar. Revisamos la jarcia, probamos los equipos y adaptamos el velero para las largas travesías en aguas del norte.',
    descripcion_en = 'We’re getting El Loco David ready for ocean sailing. We’re inspecting the rigging, testing the equipment and adapting the yacht for long passages in northern waters.',
    descripcion_no = 'Før vi legger ut på havet, går vi gjennom riggen, tester utstyret og gjør El Loco David klar for lange etapper i nord.'
WHERE id = 'story-p1';

UPDATE custom_descriptions SET
    descripcion_es = 'También estamos explorando la posibilidad de contribuir a la investigación mediante la recolección de datos ambientales en el Ártico.',
    descripcion_en = 'We’re also exploring ways to contribute to research by collecting environmental data in the Arctic.',
    descripcion_no = 'Vi undersøker også muligheten for å bidra til forskning ved å samle inn miljødata i Arktis.'
WHERE id = 'story-p2';

UPDATE custom_descriptions SET
    descripcion_es = 'El Loco David es nuestro hogar y nuestro lugar de trabajo. A bordo trazamos la ruta, hacemos reparaciones y documentamos el viaje.',
    descripcion_en = 'El Loco David is both our home and our workplace. This is where we plan our route, make repairs and document the voyage.',
    descripcion_no = 'El Loco David er både hjemmet vårt og arbeidsplassen vår. Her planlegger vi ruta, utfører reparasjoner og dokumenterer reisen.'
WHERE id = 'story-p3';

UPDATE custom_descriptions SET
    descripcion_es = 'El velero no es el destino. Es lo que hace posible el viaje.',
    descripcion_en = 'The boat is not the destination. It makes the journey possible.',
    descripcion_no = 'Båten er ikke målet. Den er det som gjør reisen mulig.'
WHERE id = 'story-quote';

-- Inicio: Capitán (B10–B12)
UPDATE custom_descriptions SET
    descripcion_es = 'Capitán y líder de la expedición',
    descripcion_en = 'Captain and expedition leader',
    descripcion_no = 'Kaptein og ekspedisjonsleder'
WHERE id = 'cap-role';

UPDATE custom_descriptions SET
    descripcion_es = 'Alberto Sierra es colombiano y noruego. El mar forma parte de su vida desde hace casi cinco décadas.',
    descripcion_en = 'Alberto Sierra is Colombian and Norwegian. The sea has been part of his life for nearly five decades.',
    descripcion_no = 'Alberto Sierra er colombianer og nordmann. Havet har vært en del av livet hans i snart femti år.'
WHERE id = 'cap-p1';

UPDATE custom_descriptions SET
    descripcion_es = 'Desde febrero de 1977 hasta finales de febrero de 1979 prestó servicio en la Infantería de Marina de Colombia. De 1981 a 1984 navegó en la marina mercante internacional.',
    descripcion_en = 'He served in the Colombian Marine Corps from February 1977 through the end of February 1979. From 1981 to 1984, he sailed in the international merchant fleet.',
    descripcion_no = 'Fra februar 1977 til og med februar 1979 tjenestegjorde han i det colombianske marineinfanteriet. Fra 1981 til 1984 seilte han i den internasjonale handelsflåten.'
WHERE id = 'cap-p2';

UPDATE custom_descriptions SET
    descripcion_es = 'Alberto ha cruzado el Atlántico nueve veces a bordo de otras embarcaciones, ocho en buques mercantes y una en velero. También ha cruzado el Pacífico dos veces y tiene muchos años de experiencia en navegación a vela y regatas en aguas europeas.',
    descripcion_en = 'Alberto crossed the Atlantic nine times on other vessels, eight times on merchant ships and once under sail. He has also crossed the Pacific twice and has many years of experience cruising and racing in European waters.',
    descripcion_no = 'Alberto har krysset Atlanterhavet ni ganger på andre fartøy, åtte i handelsflåten og én under seil. Han har også krysset Stillehavet to ganger. I europeiske farvann har han mange års erfaring med både turseiling og regattaer.'
WHERE id = 'cap-p3';

UPDATE custom_descriptions SET
    descripcion_es = 'Como capitán de El Loco David, hoy dirige los preparativos de una expedición que une a sus dos países, Colombia y Noruega.',
    descripcion_en = 'As captain of El Loco David, he now leads preparations for an expedition that brings together his two home countries, Colombia and Norway.',
    descripcion_no = 'Som kaptein på El Loco David leder han nå forberedelsene til en ekspedisjon som knytter sammen de to hjemlandene hans, Colombia og Norge.'
WHERE id = 'cap-p4';

UPDATE custom_descriptions SET
    descripcion_es = 'El plan es navegar hasta Groenlandia y continuar hacia el Ártico canadiense. Desde allí, Alberto intentará atravesar el Paso del Noroeste de este a oeste antes de poner rumbo a Alaska.',
    descripcion_en = 'The plan is to sail to Greenland and on into the Canadian Arctic. From there, Alberto will attempt to sail through the Northwest Passage from east to west before setting course for Alaska.',
    descripcion_no = 'Planen er å seile til Grønland og videre inn i det kanadiske Arktis. Der vil Alberto forsøke å seile gjennom Nordvestpassasjen fra øst til vest før han setter kursen mot Alaska.'
WHERE id = 'cap-p5';

UPDATE custom_descriptions SET
    descripcion_es = 'Dos países. Una vida ligada al mar. Una expedición.',
    descripcion_en = 'Two countries. One life shaped by the sea. One expedition.',
    descripcion_no = 'To land. Ett liv knyttet til havet. Én ekspedisjon.'
WHERE id = 'cap-lema';

-- Sobre nosotros (C03, C05, C07)
UPDATE custom_descriptions SET
    label = '¿Qué es El Loco David? - Párrafo 1',
    descripcion_es = 'El Loco David es el velero en el que vivo y que preparo para una expedición al Ártico. Hay días en que planeo una travesía oceánica y otros en que levanto el piso de la cabina para seguir el recorrido de una manguera de agua.',
    descripcion_en = 'El Loco David is the sailing yacht I live on and am preparing for an Arctic expedition. Some days I plan an ocean crossing. Other days I lift the floorboards to trace a water line.',
    descripcion_no = 'El Loco David er seilbåten jeg bor på og gjør klar for en ekspedisjon til Arktis. Den ene dagen planlegger jeg en havkryssing. Den neste løfter jeg dørken for å finne ut hvor en vannslange går.'
WHERE id = 'about-p1-1';

UPDATE custom_descriptions SET
    label = '¿Qué es El Loco David? - Párrafo 2',
    descripcion_es = 'En la bitácora comparto lo que sale bien, lo que sale mal y lo que aprendo en el camino.',
    descripcion_en = 'In the logbook, I share what goes well, what goes wrong and what I learn along the way.',
    descripcion_no = 'I loggboka deler jeg det som går bra, det som går galt, og det jeg lærer underveis.'
WHERE id = 'about-p1-2';

UPDATE custom_descriptions SET
    label = 'Cómo empezó esta historia - Párrafo 1',
    descripcion_es = 'Soy Alberto Sierra. Nací en Fusagasugá, Colombia, y hoy vivo a bordo de un velero en Noruega.',
    descripcion_en = 'My name is Alberto Sierra. I was born in Fusagasugá, Colombia, and today I live aboard a sailing yacht in Norway.',
    descripcion_no = 'Jeg heter Alberto Sierra. Jeg ble født i Fusagasugá i Colombia og bor i dag om bord på en seilbåt i Norge.'
WHERE id = 'about-p2-1';

UPDATE custom_descriptions SET
    label = 'Cómo empezó esta historia - Párrafo 2',
    descripcion_es = 'Ya había cruzado el Atlántico en buques mercantes y en velero. Quería volver a navegar en alta mar, esta vez como capitán de mi propio barco. Así empezó el trabajo a bordo de El Loco David.',
    descripcion_en = 'I’d crossed the Atlantic on merchant ships and under sail. I wanted to head out to sea again, this time as skipper of my own boat. That’s how the work on El Loco David began.',
    descripcion_no = 'Jeg hadde krysset Atlanterhavet både på handelsskip og under seil. Nå ville jeg ut på havet igjen, denne gangen som skipper på egen båt. Slik begynte arbeidet med El Loco David.'
WHERE id = 'about-p2-2';

UPDATE custom_descriptions SET
    label = 'Rumbo al Paso del Noroeste - Párrafo 1',
    descripcion_es = 'Todavía no sé qué puertos visitaré dentro de cinco años. Mi sueño es llegar a Groenlandia y, desde allí, intentar navegar hacia el oeste por el Ártico canadiense rumbo a Alaska.',
    descripcion_en = 'I don’t yet know which ports I’ll visit five years from now. My dream is to reach Greenland and then try to sail west through the Canadian Arctic towards Alaska.',
    descripcion_no = 'Jeg vet ennå ikke hvilke havner jeg vil besøke om fem år. Drømmen er å nå Grønland og derfra forsøke å seile vestover gjennom det kanadiske Arktis mot Alaska.'
WHERE id = 'about-p3-1';

UPDATE custom_descriptions SET
    label = 'Rumbo al Paso del Noroeste - Párrafo 2',
    descripcion_es = 'El viaje empieza mucho antes de soltar las amarras.',
    descripcion_en = 'The voyage begins long before we cast off.',
    descripcion_no = 'Reisen begynner lenge før vi kaster loss.'
WHERE id = 'about-p3-2';

-- Donaciones (E03)
UPDATE custom_descriptions SET
    descripcion_es = 'Tu aporte nos ayuda a mantener a El Loco David, mejorar los equipos de seguridad y documentar el viaje, desde los primeros preparativos en puerto hasta la vida en alta mar.',
    descripcion_en = 'Your contribution helps us maintain El Loco David, upgrade safety equipment and document the voyage, from the first preparations in port to life at sea.',
    descripcion_no = 'Bidraget ditt hjelper oss med å vedlikeholde El Loco David, oppgradere sikkerhetsutstyret og dokumentere reisen fra de første forberedelsene i havn til livet på havet.'
WHERE id = 'donar-desc';

-- Eliminar claves obsoletas de párrafos que se consolidaron o quitaron
DELETE FROM custom_descriptions
WHERE id IN (
    'about-p1-3', 'about-p1-4',
    'about-p2-3', 'about-p2-4',
    'about-p3-3', 'about-p3-4', 'about-p3-5',
    'story-p4', 'story-p5'
);

-- Revisar los cambios con el SELECT del paso 1 antes de confirmar:
-- COMMIT;
-- (o ROLLBACK; si algo no coincide)
