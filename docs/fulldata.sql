CREATE DATABASE IF NOT EXISTS chronicdisease_data
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE chronicdisease_data;

CREATE TABLE IF NOT EXISTS app_user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(255) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(50) NOT NULL,
  email VARCHAR(255),
  phone VARCHAR(50),
  create_time DATETIME,
  update_time DATETIME,
  last_login_time DATETIME,
  status INT,
  INDEX idx_app_user_role (role),
  INDEX idx_app_user_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS patient_record (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT,
  name VARCHAR(255),
  gender VARCHAR(20),
  birth_date DATETIME,
  medical_history TEXT,
  contact_info VARCHAR(255),
  create_time DATETIME,
  INDEX idx_patient_record_user_id (user_id),
  UNIQUE KEY uk_patient_record_user_id (user_id),
  CONSTRAINT fk_patient_record_user
    FOREIGN KEY (user_id) REFERENCES app_user(id)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS alert_rule (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255),
  metric VARCHAR(100),
  operator VARCHAR(20),
  threshold DOUBLE,
  continuous_count INT,
  silent_hours INT,
  level VARCHAR(50),
  message_template TEXT,
  enabled TINYINT(1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS doctor_schedule (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  doctor_id BIGINT,
  schedule_date DATETIME,
  time_slot VARCHAR(100),
  total_slots INT,
  available_slots INT,
  INDEX idx_doctor_schedule_doctor_id (doctor_id),
  CONSTRAINT fk_doctor_schedule_doctor
    FOREIGN KEY (doctor_id) REFERENCES app_user(id)
    ON UPDATE CASCADE
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS doctor_patient (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  doctor_id BIGINT,
  patient_id BIGINT,
  create_time DATETIME,
  INDEX idx_doctor_patient_doctor_id (doctor_id),
  INDEX idx_doctor_patient_patient_id (patient_id),
  UNIQUE KEY uk_doctor_patient (doctor_id, patient_id),
  CONSTRAINT fk_doctor_patient_doctor
    FOREIGN KEY (doctor_id) REFERENCES app_user(id)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_doctor_patient_patient
    FOREIGN KEY (patient_id) REFERENCES patient_record(id)
    ON UPDATE CASCADE
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS medical_record (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  patient_id BIGINT,
  doctor_id BIGINT,
  diagnosis VARCHAR(255),
  treatment_plan TEXT,
  medication VARCHAR(255),
  record_time DATETIME,
  notes TEXT,
  INDEX idx_medical_record_patient_id (patient_id),
  INDEX idx_medical_record_doctor_id (doctor_id),
  CONSTRAINT fk_medical_record_patient
    FOREIGN KEY (patient_id) REFERENCES patient_record(id)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_medical_record_doctor
    FOREIGN KEY (doctor_id) REFERENCES app_user(id)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS appointment (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  patient_id BIGINT,
  doctor_id BIGINT,
  schedule_id BIGINT,
  appointment_time DATETIME,
  status VARCHAR(50),
  INDEX idx_appointment_patient_id (patient_id),
  INDEX idx_appointment_doctor_id (doctor_id),
  INDEX idx_appointment_schedule_id (schedule_id),
  CONSTRAINT fk_appointment_patient
    FOREIGN KEY (patient_id) REFERENCES patient_record(id)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_appointment_doctor
    FOREIGN KEY (doctor_id) REFERENCES app_user(id)
    ON UPDATE CASCADE
    ON DELETE SET NULL,
  CONSTRAINT fk_appointment_schedule
    FOREIGN KEY (schedule_id) REFERENCES doctor_schedule(id)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS alert_record (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  patient_id BIGINT,
  alert_type VARCHAR(50),
  alert_message TEXT,
  alert_time DATETIME,
  is_handled TINYINT(1),
  handle_time DATETIME,
  handler VARCHAR(255),
  level VARCHAR(50),
  status VARCHAR(50),
  rule_id BIGINT,
  handle_result TEXT,
  INDEX idx_alert_record_patient_id (patient_id),
  INDEX idx_alert_record_rule_id (rule_id),
  CONSTRAINT fk_alert_record_patient
    FOREIGN KEY (patient_id) REFERENCES patient_record(id)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_alert_record_rule
    FOREIGN KEY (rule_id) REFERENCES alert_rule(id)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS audit_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT,
  username VARCHAR(255),
  action VARCHAR(100),
  method VARCHAR(20),
  path VARCHAR(255),
  ip VARCHAR(45),
  create_time DATETIME,
  detail TEXT,
  INDEX idx_audit_log_user_id (user_id),
  CONSTRAINT fk_audit_log_user
    FOREIGN KEY (user_id) REFERENCES app_user(id)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS followup_task (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  patient_id BIGINT,
  doctor_id BIGINT,
  due_time DATETIME,
  status VARCHAR(50),
  content TEXT,
  feedback TEXT,
  create_time DATETIME,
  complete_time DATETIME,
  INDEX idx_followup_task_patient_id (patient_id),
  INDEX idx_followup_task_doctor_id (doctor_id),
  CONSTRAINT fk_followup_task_patient
    FOREIGN KEY (patient_id) REFERENCES patient_record(id)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_followup_task_doctor
    FOREIGN KEY (doctor_id) REFERENCES app_user(id)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS health_indicator (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  patient_id BIGINT,
  blood_sugar DOUBLE,
  systolic_pressure DOUBLE,
  diastolic_pressure DOUBLE,
  weight DOUBLE,
  heart_rate INT,
  record_date DATETIME,
  notes TEXT,
  INDEX idx_health_indicator_patient_id (patient_id),
  INDEX idx_health_indicator_patient_date (patient_id, record_date),
  CONSTRAINT fk_health_indicator_patient
    FOREIGN KEY (patient_id) REFERENCES patient_record(id)
    ON UPDATE CASCADE
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

USE chronicdisease_data;

INSERT INTO app_user (username, password, role, email, phone, create_time, update_time, last_login_time, status)
VALUES
  ('admin', '$2a$10$uOrO1pIXwdmOfoK26NVuSOZLl.cwu/8xrvDlbV8/4VUIBOmAKzDi2', 'ADMIN', 'admin@example.com', '13800000000', '2024-01-01 09:00:00', '2024-01-10 09:00:00', '2024-01-10 09:00:00', 1),
  ('dr_zhang', '$2a$10$luo0y1DyNn/cYYAWE2cO7OvK4XZoC/PKRZwW9V6.7RPcojkoATpqq', 'DOCTOR', 'zhang@example.com', '13900000001', '2024-01-02 10:00:00', '2024-01-10 10:00:00', '2024-01-10 10:00:00', 1),
  ('dr_li', '$2a$10$luo0y1DyNn/cYYAWE2cO7OvK4XZoC/PKRZwW9V6.7RPcojkoATpqq', 'DOCTOR', 'li@example.com', '13900000002', '2024-01-02 10:30:00', '2024-01-10 10:30:00', '2024-01-10 10:30:00', 1),
  ('patient_wang', '$2a$10$SlC3x3IaEV.PmcmQCmtqiuH50JViM8wUGnNnnoTDBONJ6CWolLsL2', 'PATIENT', 'wang@example.com', '13700000001', '2024-01-03 08:00:00', '2024-01-10 08:00:00', '2024-01-10 08:00:00', 1),
  ('patient_zhao', '$2a$10$SlC3x3IaEV.PmcmQCmtqiuH50JViM8wUGnNnnoTDBONJ6CWolLsL2', 'PATIENT', 'zhao@example.com', '13700000002', '2024-01-03 08:30:00', '2024-01-10 08:30:00', '2024-01-10 08:30:00', 1);

SET @admin_id := (SELECT id FROM app_user WHERE username = 'admin' LIMIT 1);
SET @dr_zhang_id := (SELECT id FROM app_user WHERE username = 'dr_zhang' LIMIT 1);
SET @dr_li_id := (SELECT id FROM app_user WHERE username = 'dr_li' LIMIT 1);
SET @patient_wang_user_id := (SELECT id FROM app_user WHERE username = 'patient_wang' LIMIT 1);
SET @patient_zhao_user_id := (SELECT id FROM app_user WHERE username = 'patient_zhao' LIMIT 1);
SET @day0 := DATE_SUB(CURDATE(), INTERVAL 6 DAY);
SET @day1 := DATE_SUB(CURDATE(), INTERVAL 5 DAY);
SET @day2 := DATE_SUB(CURDATE(), INTERVAL 4 DAY);
SET @day3 := DATE_SUB(CURDATE(), INTERVAL 3 DAY);
SET @day4 := DATE_SUB(CURDATE(), INTERVAL 2 DAY);
SET @day5 := DATE_SUB(CURDATE(), INTERVAL 1 DAY);
SET @day6 := CURDATE();
SET @schedule_date := DATE_ADD(CURDATE(), INTERVAL 2 DAY);

INSERT INTO patient_record (user_id, name, gender, birth_date, medical_history, contact_info, create_time)
SELECT @patient_wang_user_id, '王伟', '男', '1985-05-12 00:00:00', '2型糖尿病，高血压', '13888888801', TIMESTAMP(@day4, '09:00:00')
WHERE @patient_wang_user_id IS NOT NULL;

INSERT INTO patient_record (user_id, name, gender, birth_date, medical_history, contact_info, create_time)
SELECT @patient_zhao_user_id, '赵玲', '女', '1990-09-20 00:00:00', '高脂血症', '13888888802', TIMESTAMP(@day4, '09:30:00')
WHERE @patient_zhao_user_id IS NOT NULL;

SET @patient_wang_id := (SELECT id FROM patient_record WHERE user_id = @patient_wang_user_id LIMIT 1);
SET @patient_zhao_id := (SELECT id FROM patient_record WHERE user_id = @patient_zhao_user_id LIMIT 1);

INSERT INTO alert_rule (name, metric, operator, threshold, continuous_count, silent_hours, level, message_template, enabled)
VALUES
  ('高血糖', 'bloodSugar', '>', 11.1, 2, 4, 'HIGH', '血糖过高：{{value}}', 1),
  ('收缩压偏高', 'systolicPressure', '>', 160.0, 2, 6, 'MEDIUM', '收缩压偏高：{{value}}', 1);

SET @rule_high_sugar := (SELECT id FROM alert_rule WHERE name = '高血糖' LIMIT 1);
SET @rule_high_systolic := (SELECT id FROM alert_rule WHERE name = '收缩压偏高' LIMIT 1);

INSERT INTO doctor_schedule (doctor_id, schedule_date, time_slot, total_slots, available_slots)
SELECT @dr_zhang_id, @schedule_date, '09:00-12:00', 10, 7
WHERE @dr_zhang_id IS NOT NULL;

INSERT INTO doctor_schedule (doctor_id, schedule_date, time_slot, total_slots, available_slots)
SELECT @dr_li_id, @schedule_date, '13:30-17:00', 8, 6
WHERE @dr_li_id IS NOT NULL;

SET @schedule_zhang_id := (
  SELECT id FROM doctor_schedule
  WHERE doctor_id = @dr_zhang_id
    AND schedule_date = @schedule_date
    AND time_slot = '09:00-12:00'
  LIMIT 1
);
SET @schedule_li_id := (
  SELECT id FROM doctor_schedule
  WHERE doctor_id = @dr_li_id
    AND schedule_date = @schedule_date
    AND time_slot = '13:30-17:00'
  LIMIT 1
);

INSERT INTO doctor_patient (doctor_id, patient_id, create_time)
SELECT @dr_zhang_id, @patient_wang_id, TIMESTAMP(@day3, '10:00:00')
WHERE @dr_zhang_id IS NOT NULL AND @patient_wang_id IS NOT NULL;

INSERT INTO doctor_patient (doctor_id, patient_id, create_time)
SELECT @dr_li_id, @patient_zhao_id, TIMESTAMP(@day3, '10:30:00')
WHERE @dr_li_id IS NOT NULL AND @patient_zhao_id IS NOT NULL;

INSERT INTO medical_record (patient_id, doctor_id, diagnosis, treatment_plan, medication, record_time, notes)
SELECT @patient_wang_id, @dr_zhang_id, '2型糖尿病', '饮食控制与运动，监测血糖', '二甲双胍', TIMESTAMP(@day2, '14:00:00'), '两周后复诊'
WHERE @patient_wang_id IS NOT NULL AND @dr_zhang_id IS NOT NULL;

INSERT INTO medical_record (patient_id, doctor_id, diagnosis, treatment_plan, medication, record_time, notes)
SELECT @patient_zhao_id, @dr_li_id, '高脂血症', '低脂饮食，规律运动', '阿托伐他汀', TIMESTAMP(@day2, '15:00:00'), '一个月后复查血脂'
WHERE @patient_zhao_id IS NOT NULL AND @dr_li_id IS NOT NULL;

INSERT INTO appointment (patient_id, doctor_id, schedule_id, appointment_time, status)
SELECT @patient_wang_id, @dr_zhang_id, @schedule_zhang_id, TIMESTAMP(@schedule_date, '09:30:00'), 'BOOKED'
WHERE @patient_wang_id IS NOT NULL AND @dr_zhang_id IS NOT NULL AND @schedule_zhang_id IS NOT NULL;

INSERT INTO appointment (patient_id, doctor_id, schedule_id, appointment_time, status)
SELECT @patient_zhao_id, @dr_li_id, @schedule_li_id, TIMESTAMP(@schedule_date, '14:00:00'), 'BOOKED'
WHERE @patient_zhao_id IS NOT NULL AND @dr_li_id IS NOT NULL AND @schedule_li_id IS NOT NULL;

INSERT INTO alert_record (patient_id, alert_type, alert_message, alert_time, is_handled, handle_time, handler, level, status, rule_id, handle_result)
SELECT @patient_wang_id, '高血糖', '血糖超过阈值', TIMESTAMP(@day5, '07:30:00'), 0, NULL, NULL, 'HIGH', 'OPEN', @rule_high_sugar, NULL
WHERE @patient_wang_id IS NOT NULL AND @rule_high_sugar IS NOT NULL;

INSERT INTO alert_record (patient_id, alert_type, alert_message, alert_time, is_handled, handle_time, handler, level, status, rule_id, handle_result)
SELECT @patient_zhao_id, '收缩压偏高', '收缩压升高', TIMESTAMP(@day5, '08:00:00'), 1, TIMESTAMP(@day5, '09:00:00'), '李医生', 'MEDIUM', 'CLOSED', @rule_high_systolic, '已告知患者注意休息'
WHERE @patient_zhao_id IS NOT NULL AND @rule_high_systolic IS NOT NULL;

INSERT INTO followup_task (patient_id, doctor_id, due_time, status, content, feedback, create_time, complete_time)
SELECT @patient_wang_id, @dr_zhang_id, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 3 DAY), '10:00:00'), 'PENDING', '每周血糖复查', NULL, TIMESTAMP(@day6, '08:00:00'), NULL
WHERE @patient_wang_id IS NOT NULL AND @dr_zhang_id IS NOT NULL;

INSERT INTO followup_task (patient_id, doctor_id, due_time, status, content, feedback, create_time, complete_time)
SELECT @patient_zhao_id, @dr_li_id, TIMESTAMP(@day6, '10:00:00'), 'COMPLETED', '饮食指导随访', '患者反馈有所改善', TIMESTAMP(@day5, '16:30:00'), TIMESTAMP(@day6, '11:00:00')
WHERE @patient_zhao_id IS NOT NULL AND @dr_li_id IS NOT NULL;

INSERT INTO health_indicator (patient_id, blood_sugar, systolic_pressure, diastolic_pressure, weight, heart_rate, record_date, notes)
SELECT @patient_wang_id, 10.8, 152.0, 96.0, 78.8, 86, TIMESTAMP(@day0, '07:00:00'), '空腹测量' WHERE @patient_wang_id IS NOT NULL
UNION ALL
SELECT @patient_wang_id, 9.6, 148.0, 94.0, 78.6, 84, TIMESTAMP(@day1, '07:00:00'), '空腹测量' WHERE @patient_wang_id IS NOT NULL
UNION ALL
SELECT @patient_wang_id, 11.2, 155.0, 97.0, 78.4, 88, TIMESTAMP(@day2, '07:00:00'), '空腹测量' WHERE @patient_wang_id IS NOT NULL
UNION ALL
SELECT @patient_wang_id, 8.9, 146.0, 92.0, 78.3, 82, TIMESTAMP(@day3, '07:00:00'), '空腹测量' WHERE @patient_wang_id IS NOT NULL
UNION ALL
SELECT @patient_wang_id, 10.1, 150.0, 95.0, 78.2, 85, TIMESTAMP(@day4, '07:00:00'), '空腹测量' WHERE @patient_wang_id IS NOT NULL
UNION ALL
SELECT @patient_wang_id, 9.8, 149.0, 94.0, 78.4, 83, TIMESTAMP(@day5, '07:00:00'), '空腹测量' WHERE @patient_wang_id IS NOT NULL
UNION ALL
SELECT @patient_wang_id, 12.3, 150.0, 95.0, 78.5, 88, TIMESTAMP(@day6, '07:00:00'), '空腹测量' WHERE @patient_wang_id IS NOT NULL;

INSERT INTO health_indicator (patient_id, blood_sugar, systolic_pressure, diastolic_pressure, weight, heart_rate, record_date, notes)
SELECT @patient_zhao_id, 6.4, 142.0, 90.0, 62.4, 74, TIMESTAMP(@day0, '07:15:00'), '晨起测量' WHERE @patient_zhao_id IS NOT NULL
UNION ALL
SELECT @patient_zhao_id, 6.0, 138.0, 88.0, 62.3, 72, TIMESTAMP(@day1, '07:15:00'), '晨起测量' WHERE @patient_zhao_id IS NOT NULL
UNION ALL
SELECT @patient_zhao_id, 5.8, 135.0, 86.0, 62.2, 70, TIMESTAMP(@day2, '07:15:00'), '晨起测量' WHERE @patient_zhao_id IS NOT NULL
UNION ALL
SELECT @patient_zhao_id, 6.3, 140.0, 89.0, 62.1, 71, TIMESTAMP(@day3, '07:15:00'), '晨起测量' WHERE @patient_zhao_id IS NOT NULL
UNION ALL
SELECT @patient_zhao_id, 6.7, 145.0, 92.0, 62.1, 75, TIMESTAMP(@day4, '07:15:00'), '晨起测量' WHERE @patient_zhao_id IS NOT NULL
UNION ALL
SELECT @patient_zhao_id, 6.2, 148.0, 94.0, 62.0, 74, TIMESTAMP(@day5, '07:15:00'), '晨起测量' WHERE @patient_zhao_id IS NOT NULL
UNION ALL
SELECT @patient_zhao_id, 6.1, 165.0, 100.0, 62.0, 76, TIMESTAMP(@day6, '07:15:00'), '晨起测量' WHERE @patient_zhao_id IS NOT NULL;

INSERT INTO audit_log (user_id, username, action, method, path, ip, create_time, detail)
SELECT @admin_id, 'admin', 'LOGIN', 'POST', '/api/auth/login', '127.0.0.1', TIMESTAMP(@day6, '09:00:00'), '管理员登录'
WHERE @admin_id IS NOT NULL;

INSERT INTO audit_log (user_id, username, action, method, path, ip, create_time, detail)
SELECT @dr_zhang_id, 'dr_zhang', 'CREATE', 'POST', '/api/medical-records', '127.0.0.1', TIMESTAMP(@day6, '10:15:00'), '为患者创建病历'
WHERE @dr_zhang_id IS NOT NULL;
