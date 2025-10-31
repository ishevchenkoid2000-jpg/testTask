package ru.tren.test_task_for_softmoushn.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.postgresql.util.PGobject;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class DbUpdateService {

    private final XMLDataService xmlDataService;
    private final JdbcTemplate jdbcTemplate;

    public DbUpdateService(XMLDataService xmlDataService, JdbcTemplate jdbcTemplate) {
        this.xmlDataService = xmlDataService;
        this.jdbcTemplate = jdbcTemplate;

    }

    public ArrayList<String> getTableNames() {
        ArrayList<String> tableNames = new ArrayList<>();
        tableNames.add("currency");
        tableNames.add("categories");
        tableNames.add("offers");
        return tableNames;
    }

    public String getTableDML(String tableName) {
        return switch (tableName.toLowerCase()) {
            case "currency" ->  "CREATE TABLE currency (id VARCHAR(10) PRIMARY KEY, rate NUMERIC);";
            case "categories" -> "CREATE TABLE categories (id INT PRIMARY KEY, parentId INT, name TEXT);";
            case "offers" -> """
                CREATE TABLE offers (
                    id INT PRIMARY KEY,
                    available BOOLEAN,
                    url TEXT,
                    price NUMERIC,
                    currencyId VARCHAR(10),
                    categoryId INT,
                    picture TEXT,
                    name TEXT,
                    vendor TEXT,
                    vendorCode TEXT UNIQUE,
                    description TEXT,
                    count INT,
                    params JSONB
                );
                """;
            default -> throw new IllegalStateException("Такой таблицы нет: " + tableName);
        };
    }

    public void update(){
        try {
            List<Map<String, Object>> offers = xmlDataService.getOffers();
            List<Map<String, Object>> categories = xmlDataService.getCategories();
            List<Map<String, Object>> currencies = xmlDataService.getCurrencies();

            updateCategories(categories);
            updateCurrencies(currencies);
            updateOffers(offers);

        } catch (Exception e) {
            throw new IllegalStateException("Ошибка при обновлении БД: " + e.getMessage(), e);
        }
    }

    public void update(String tableName) {
        switch (tableName.toLowerCase()) {
            case "offers":
                try {
                    updateOffers(xmlDataService.getOffers());
                } catch (Exception e) {
                    throw new IllegalStateException("Ошибка при обновлении offers: " + e.getMessage(), e);
                }
                break;
            case "categories":
                try {
                    updateCategories(xmlDataService.getCategories());
                } catch (Exception e) {
                    throw new IllegalStateException("Ошибка при обновлении categories: " + e.getMessage(), e);
                }
                break;
            case "currency":
                try {
                    updateCurrencies(xmlDataService.getCurrencies());
                } catch (Exception e) {
                    throw new IllegalStateException("Ошибка при обновлении currency: " + e.getMessage(), e);
                }
                break;
            default:
                throw new IllegalArgumentException("Неизвестная таблица: " + tableName);
        }
    }

    private void updateOffers(List<Map<String, Object>> offers) {
        ObjectMapper objectMapper = new ObjectMapper();

        for (Map<String, Object> offer : offers) {
            String sql = """
            INSERT INTO offers (id, available, url, price, currencyid, categoryid, picture,
                                name, vendor, vendorcode, description, count, params)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (vendorcode) DO UPDATE SET
            id = EXCLUDED.id,
              available = EXCLUDED.available,
              url = EXCLUDED.url,
              price = EXCLUDED.price,
              currencyid = EXCLUDED.currencyid,
              categoryid = EXCLUDED.categoryid,
              picture = EXCLUDED.picture,
              name = EXCLUDED.name,
              vendor = EXCLUDED.vendor,
              vendorcode = EXCLUDED.vendorcode,
              description = EXCLUDED.description,
              count = EXCLUDED.count,
              params = EXCLUDED.params;
            """;

            try {
                Object paramsObj = offer.get("params");
                PGobject jsonbObject = new PGobject();
                jsonbObject.setType("jsonb");

                if (paramsObj != null) {
                    String json = objectMapper.writeValueAsString(paramsObj);
                    jsonbObject.setValue(json);
                } else {
                    jsonbObject.setValue("{}");
                }

                jdbcTemplate.update(sql,
                        offer.get("id"),
                        offer.get("available"),
                        offer.get("url"),
                        offer.get("price"),
                        offer.get("currencyid"),
                        offer.get("categoryid"),
                        offer.get("picture"),
                        offer.get("name"),
                        offer.get("vendor"),
                        offer.get("vendorcode"),
                        offer.get("description"),
                        offer.get("count"),
                        jsonbObject
                );
            } catch (Exception e) {
                throw new IllegalStateException("Ошибка при обновлении offers: " + e.getMessage(), e);
            }
        }
    }


    private void updateCategories(List<Map<String, Object>> categories) {
        for (Map<String, Object> category : categories) {
            jdbcTemplate.update("""
                INSERT INTO categories (id, parentId, name)
                VALUES (?, ?, ?)
                ON CONFLICT (id) DO UPDATE
                SET parentId = EXCLUDED.parentId,
                    name = EXCLUDED.name
            """,
                    category.get("id"),
                    category.get("parentId"),
                    category.get("name")
            );
        }
    }

    private void updateCurrencies(List<Map<String, Object>> currencies) {
        for (Map<String, Object> currency : currencies) {
            jdbcTemplate.update("""
                INSERT INTO currency (id, rate)
                VALUES (?, ?)
                ON CONFLICT (id) DO UPDATE
                SET rate = EXCLUDED.rate
            """,
                    currency.get("id"),
                    currency.get("rate")
            );
        }
    }


}
