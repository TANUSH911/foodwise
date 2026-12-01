-- =====================================================================
-- Sign-in accounts for the desktop app. One fixed account per team
-- member; there is no sign-up screen. Only a salted PBKDF2 hash of each
-- password is stored (see AuthService), never the password itself.
-- All accounts share one household pantry.
-- =====================================================================

CREATE TABLE app_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    username      VARCHAR(40)  NOT NULL,              -- lower case, used to sign in
    display_name  VARCHAR(60)  NOT NULL,              -- shown in the app
    password_hash VARCHAR(200) NOT NULL,              -- pbkdf2-sha256$iterations$salt$hash
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_app_user PRIMARY KEY (id),
    CONSTRAINT uq_app_user_username UNIQUE (username)
);

INSERT INTO app_user (username, display_name, password_hash) VALUES
('bhavana', 'Bhavana', 'pbkdf2-sha256$120000$jqz4NakGsWvwbOBVkul5vQ==$tflvTkPCUyfnRhkvdoKWYYfcqHlNko8mCtzTVag0FsY='),
('pragnya', 'Pragnya', 'pbkdf2-sha256$120000$IYdQizMNKmRDj+tsO+oQig==$WPHD6PsZ1LO3JV32hG6Vz62nnxaz043mKDuD1wwnXec='),
('paramathma', 'Paramathma', 'pbkdf2-sha256$120000$Qn2v0nG5cXL4vZDSckq4wQ==$MCID0QdtAzStARtPPK2xK/YArrmtOLYyqxswrfD+954='),
('tanush', 'Tanush', 'pbkdf2-sha256$120000$Ui22D23iNLUXow1jP6Z7Jg==$mSjKjp9n8uXOP5COIGH6N4f/ooPYHa/W9nfuEXEymhg=');
