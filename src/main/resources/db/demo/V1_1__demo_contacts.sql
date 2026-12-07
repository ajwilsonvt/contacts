-- Fictional demo contacts (555-01xx numbers, example.test addresses).
-- Several near-duplicates are included on purpose so duplicate detection has
-- something to find.

INSERT INTO contact (id, name, organization, phone, email, notes) VALUES
 (1,  'Robert Alvarez',    'Northwind Labs',   '(555) 010-0101', 'robert.alvarez@example.test', 'Met at the spring robotics meetup.'),
 (2,  'Bob Alvarez',       'Northwind Labs',   '+1 555-010-0101', NULL,                         'Prefers text over email.'),
 (3,  'José García',       'Harbor Clinic',    '555.010.0102',   'jose.garcia@example.test',   NULL),
 (4,  'Jose Garcia',       NULL,               NULL,             'JOSE.GARCIA@example.test',   'Dentist referral.'),
 (5,  'Priya Raman',       'Bluebird Studio',  '555-010-0103',   'priya@example.test',         'Designer for the website refresh.'),
 (6,  'Raman Priya',       'Bluebird Studio',  NULL,             NULL,                         'Imported from old phone.'),
 (7,  'Katherine Moore',   'Lakeside School',  '555-010-0104',   'kmoore@example.test',        NULL),
 (8,  'Katharine Moore',   'Lakeside School',  NULL,             NULL,                         NULL),
 (9,  'Daniel Okafor',     'Northwind Labs',   '555-010-0105',   'daniel.okafor@example.test', NULL),
 (10, 'Mei Chen',          'Harbor Clinic',    '555-010-0106',   'mei.chen@example.test',      'Front desk.'),
 (11, 'Liam O''Connor',    'Cedar & Pine',     '555-010-0107',   'liam@example.test',          'Landscaper.'),
 (12, 'Sofia Rossi',       NULL,               '555-010-0108',   'sofia.rossi@example.test',   'Neighbor; has a spare key.');

INSERT INTO contact_tag (contact_id, tag) VALUES
 (1, 'robotics'), (1, 'work'), (2, 'work'), (3, 'health'), (4, 'health'),
 (5, 'design'), (5, 'work'), (7, 'school'), (9, 'robotics'), (9, 'work'),
 (10, 'health'), (11, 'home'), (12, 'home'), (12, 'neighbors');

-- Keep generated ids clear of the explicit ones above.
ALTER TABLE contact ALTER COLUMN id RESTART WITH 1000;
