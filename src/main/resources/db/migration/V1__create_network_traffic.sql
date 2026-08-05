CREATE TABLE network_traffic (
    id                BIGSERIAL PRIMARY KEY,
    captured_at       TIMESTAMPTZ NOT NULL,
    protocol          VARCHAR(16) NOT NULL,
    source_ip         VARCHAR(45) NOT NULL,
    source_port       INTEGER,
    destination_ip    VARCHAR(45) NOT NULL,
    destination_port  INTEGER,
    byte_count        BIGINT NOT NULL,
    packet_count      BIGINT,
    agent_hostname    VARCHAR(255),
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_network_traffic_captured_at    ON network_traffic (captured_at DESC);
CREATE INDEX idx_network_traffic_source_ip      ON network_traffic (source_ip);
CREATE INDEX idx_network_traffic_destination_ip ON network_traffic (destination_ip);
