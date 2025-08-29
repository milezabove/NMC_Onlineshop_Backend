CREATE TABLE article (
                         article_id BIGSERIAL PRIMARY KEY,
                         name        VARCHAR(255),
                         description TEXT,
                         price       DOUBLE PRECISION,
                         category    VARCHAR(255),
                         image_url   VARCHAR(512)
);

CREATE TABLE app_user (
                          user_id BIGSERIAL PRIMARY KEY,
                          email   VARCHAR(255),
                          password VARCHAR(255)
);

CREATE TABLE orders (
                        order_id    BIGSERIAL PRIMARY KEY,
                        user_id     BIGINT,
                        order_date  TIMESTAMP,
                        order_status VARCHAR(100)
);

CREATE TABLE order_articles (
                                order_id   BIGINT,
                                article_id BIGINT,
                                quantity   INT,
                                PRIMARY KEY (order_id, article_id)
);
