CREATE TABLE contact (
    id        BIGSERIAL PRIMARY KEY,
    name      VARCHAR(150) NOT NULL,
    email     VARCHAR(150),
    phone     VARCHAR(30),
    category  VARCHAR(50),
    active    BOOLEAN NOT NULL DEFAULT true
);

CREATE TABLE notification_log (
    id                  BIGSERIAL PRIMARY KEY,
    alert_id            BIGINT REFERENCES alert(id),
    recipient_name      VARCHAR(150),
    recipient_contact   VARCHAR(150),
    channel             VARCHAR(10) NOT NULL,
    status              VARCHAR(15) NOT NULL,
    content             VARCHAR(1000),
    sent_at             TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_notification_log_alert ON notification_log(alert_id);

-- Contacts de démonstration. Le jour de la simulation réelle, on remplacera/complètera
-- cette liste par les vrais contacts (staff, quelques donneurs volontaires, etc.).
INSERT INTO contact (name, email, phone, category) VALUES


INSERT INTO public.contact (name, email, phone, category, active) VALUES
('Cellule de crise CNTS', 'cellule-crise@sangconnect.sn', '77 000 00 01', 'staff', true),
('Fatou Ndiaye', 'fatou.ndiaye@example.sn', '77 000 00 02', 'donneur_vip', false),
('Moussa Sarr', 'moussa.sarr@example.sn', '77 000 00 03', 'donneur_vip', false),
('Awa Diop', NULL, '77 123 45 67', 'donneur', false),
('Mansour DIOP', 'masslee2403@gmail.com', '70 781 70 41', 'donneur', true),
('Falilou DIAGNE', 'falilou1999@gmail.com', '78 122 24 46', 'donneur', true),
('Maimouna SOW', 'maimounasow1410@gmail.com', '77 131 99 77', 'donneur', true),
('Alexis NGODJI', 'alexismandongodji@gmail.com', '78 718 07 41', 'donneur', true);