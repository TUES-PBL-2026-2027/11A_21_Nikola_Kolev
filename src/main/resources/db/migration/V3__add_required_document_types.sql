-- A vehicle cannot be assigned without these two, so they must always exist.
INSERT INTO document_types (name, deadline_kind)
VALUES ('ГТП', 'DATE'),
       ('Гражданска отговорност', 'DATE');
