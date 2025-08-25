-- Create UOM table
CREATE TABLE IF NOT EXISTS uoms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    uom_name VARCHAR(100) NOT NULL UNIQUE,
    uom_description VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) DEFAULT 'system',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(100) DEFAULT 'system'
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_uoms_name ON uoms(uom_name);
CREATE INDEX IF NOT EXISTS idx_uoms_created_at ON uoms(created_at);
CREATE INDEX IF NOT EXISTS idx_uoms_created_by ON uoms(created_by);

-- Insert some sample data
INSERT INTO uoms (uom_name, uom_description, created_by) VALUES 
('Kilogram', 'Unit for measuring weight', 'system');

INSERT INTO uoms (uom_name, uom_description, created_by) VALUES 
('Meter', 'Unit for measuring length', 'system');

INSERT INTO uoms (uom_name, uom_description, created_by) VALUES 
('Liter', 'Unit for measuring volume', 'system');

INSERT INTO uoms (uom_name, uom_description, created_by) VALUES 
('Piece', 'Unit for counting items', 'system');

INSERT INTO uoms (uom_name, uom_description, created_by) VALUES 
('Box', 'Unit for packaging', 'system');

INSERT INTO uoms (uom_name, uom_description, created_by) VALUES 
('Gram', 'Unit for measuring small weight', 'system');

INSERT INTO uoms (uom_name, uom_description, created_by) VALUES 
('Centimeter', 'Unit for measuring small length', 'system');

INSERT INTO uoms (uom_name, uom_description, created_by) VALUES 
('Milliliter', 'Unit for measuring small volume', 'system');
