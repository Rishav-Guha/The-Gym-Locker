CREATE DATABASE IF NOT EXISTS gym_locker;
USE gym_locker;

DROP TABLE IF EXISTS locker_assignment_history;
DROP TABLE IF EXISTS lockers;
DROP TABLE IF EXISTS members;

CREATE TABLE IF NOT EXISTS members (
    member_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    plan VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS lockers (
    locker_id INT AUTO_INCREMENT PRIMARY KEY,
    locker_no VARCHAR(20) NOT NULL UNIQUE,
    member_id INT NULL,
    assigned_on DATE NULL,
    status ENUM('FREE', 'ASSIGNED') NOT NULL DEFAULT 'FREE',
    CONSTRAINT fk_locker_member
        FOREIGN KEY (member_id) REFERENCES members(member_id)
        ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS locker_assignment_history (
    history_id INT AUTO_INCREMENT PRIMARY KEY,
    locker_id INT NOT NULL,
    member_id INT NOT NULL,
    assigned_on DATE NOT NULL,
    released_on DATE NULL,
    CONSTRAINT fk_history_locker
        FOREIGN KEY (locker_id) REFERENCES lockers(locker_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_history_member
        FOREIGN KEY (member_id) REFERENCES members(member_id)
        ON DELETE CASCADE
);

INSERT INTO lockers (locker_no)
SELECT CONCAT('Locker ', LPAD(n.num, 2, '0'))
FROM (
    SELECT 1 AS num UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5
    UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9 UNION ALL SELECT 10
    UNION ALL SELECT 11 UNION ALL SELECT 12 UNION ALL SELECT 13 UNION ALL SELECT 14 UNION ALL SELECT 15
    UNION ALL SELECT 16 UNION ALL SELECT 17 UNION ALL SELECT 18 UNION ALL SELECT 19 UNION ALL SELECT 20
) n
LEFT JOIN lockers l ON l.locker_no = CONCAT('Locker ', LPAD(n.num, 2, '0'))
WHERE l.locker_no IS NULL;

DELIMITER $$

DROP PROCEDURE IF EXISTS sp_add_member $$
CREATE PROCEDURE sp_add_member(
    IN p_name VARCHAR(100),
    IN p_phone VARCHAR(20),
    IN p_plan VARCHAR(20)
)
BEGIN
    INSERT INTO members(name, phone, plan)
    VALUES (p_name, p_phone, p_plan);
END $$

DROP PROCEDURE IF EXISTS sp_assign_locker $$
CREATE PROCEDURE sp_assign_locker(
    IN p_member_id INT,
    IN p_assigned_on DATE
)
BEGIN
    DECLARE v_locker_id INT;
    DECLARE v_member_exists INT DEFAULT 0;
    DECLARE v_has_locker INT DEFAULT 0;

    SELECT COUNT(*) INTO v_member_exists
    FROM members
    WHERE member_id = p_member_id;

    IF v_member_exists = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Member not found';
    END IF;

    SELECT COUNT(*) INTO v_has_locker
    FROM lockers
    WHERE member_id = p_member_id;

    IF v_has_locker > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Member already has a locker';
    END IF;

    SELECT locker_id INTO v_locker_id
    FROM lockers
    WHERE member_id IS NULL
    ORDER BY locker_id
    LIMIT 1;

    IF v_locker_id IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No free lockers available';
    END IF;

    UPDATE lockers
    SET member_id = p_member_id,
        assigned_on = p_assigned_on,
        status = 'ASSIGNED'
    WHERE locker_id = v_locker_id;

    INSERT INTO locker_assignment_history(locker_id, member_id, assigned_on)
    VALUES (v_locker_id, p_member_id, p_assigned_on);
END $$

DROP PROCEDURE IF EXISTS sp_release_locker $$
CREATE PROCEDURE sp_release_locker(
    IN p_locker_no VARCHAR(20),
    IN p_released_on DATE
)
BEGIN
    DECLARE v_locker_id INT;
    DECLARE v_member_id INT;

    SELECT locker_id, member_id INTO v_locker_id, v_member_id
    FROM lockers
    WHERE locker_no = p_locker_no
    LIMIT 1;

    IF v_locker_id IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Locker not found';
    END IF;

    IF v_member_id IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Locker already free';
    END IF;

    UPDATE lockers
    SET member_id = NULL,
        assigned_on = NULL,
        status = 'FREE'
    WHERE locker_id = v_locker_id;

    UPDATE locker_assignment_history
    SET released_on = p_released_on
    WHERE locker_id = v_locker_id
      AND member_id = v_member_id
      AND released_on IS NULL;
END $$

DROP PROCEDURE IF EXISTS sp_view_locker_status $$
CREATE PROCEDURE sp_view_locker_status()
BEGIN
    SELECT l.locker_no,
           l.status,
           m.member_id,
           m.name,
           m.phone,
           m.plan,
           l.assigned_on
    FROM lockers l
    LEFT JOIN members m ON l.member_id = m.member_id
    ORDER BY l.locker_id;
END $$

DELIMITER ;
