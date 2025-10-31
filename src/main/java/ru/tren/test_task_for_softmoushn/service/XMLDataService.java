package ru.tren.test_task_for_softmoushn.service;

import groovy.xml.XmlSlurper;
import groovy.xml.slurpersupport.GPathResult;
import org.springframework.stereotype.Service;
import org.xml.sax.XMLReader;

import javax.xml.parsers.SAXParserFactory;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class XMLDataService {

    private static final String XML_url = "https://expro.ru/bitrix/catalog_export/export_Sai.xml";

    public GPathResult loadXml() throws Exception {

        SAXParserFactory saxParserFactory = SAXParserFactory.newInstance();

        saxParserFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", false);
        saxParserFactory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        saxParserFactory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        saxParserFactory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        saxParserFactory.setNamespaceAware(false);

        XMLReader xmlReader = saxParserFactory.newSAXParser().getXMLReader();

        XmlSlurper slurper = new XmlSlurper(xmlReader);
        return slurper.parse(new URL(XML_url).openStream());
    }

    public List<Map<String, Object>> getOffers() throws Exception {
        List<Map<String, Object>> offers = new ArrayList<>();
        GPathResult xml = loadXml();
        GPathResult shopNode = (GPathResult) xml.getProperty("shop");
        GPathResult offersNode = (GPathResult) shopNode.getProperty("offers");
        Iterable<?> offerNodes = (Iterable<?>) offersNode.getProperty("offer");

        for (Object o : offerNodes) {
            GPathResult offer = (GPathResult) o;

            String idAt = offer.getProperty("@id").toString();
            String availableAt = offer.getProperty("@available").toString();

            int id = Integer.parseInt(idAt);
            boolean available = Boolean.parseBoolean(availableAt);

            String vendorCode = offer.getProperty("vendorCode").toString();
            String name = offer.getProperty("name").toString();
            double price = Double.parseDouble(offer.getProperty("price").toString());
            String currencyId = offer.getProperty("currencyId").toString();
            int categoryId = Integer.parseInt(offer.getProperty("categoryId").toString());
            String url = offer.getProperty("url").toString();
            String picture = offer.getProperty("picture").toString();
            String vendor = offer.getProperty("vendor").toString();
            String description = offer.getProperty("description").toString();
            int count = Integer.parseInt(offer.getProperty("count").toString());

            Map<String, String> params = new HashMap<>();
            Iterable<?> paramNodes = (Iterable<?>) offer.getProperty("param");
            for (Object pObj : paramNodes) {
                GPathResult param = (GPathResult) pObj;
                String paramName = param.getProperty("@name").toString();
                String paramValue = param.text();
                params.put(paramName, paramValue);
            }

            Map<String, Object> offerMap = new HashMap<>();
            offerMap.put("id", id);
            offerMap.put("available", available);
            offerMap.put("vendorcode", vendorCode);
            offerMap.put("name", name);
            offerMap.put("price", price);
            offerMap.put("currencyid", currencyId);
            offerMap.put("categoryid", categoryId);
            offerMap.put("url", url);
            offerMap.put("picture", picture);
            offerMap.put("vendor", vendor);
            offerMap.put("description", description);
            offerMap.put("count", count);
            offerMap.put("params", params);

            offers.add(offerMap);
        }
        return offers;
    }

    public List<Map<String, Object>> getCategories() throws Exception {
        List<Map<String, Object>> categories = new ArrayList<>();
        GPathResult xml = loadXml();
        GPathResult shopNode = (GPathResult) xml.getProperty("shop");
        GPathResult categoriesNode = (GPathResult) shopNode.getProperty("categories");
        Iterable<?> categoryNodes = (Iterable<?>) categoriesNode.getProperty("category");

        for (Object o : categoryNodes) {
            GPathResult category = (GPathResult) o;

            String idAt = category.getProperty("@id").toString();
            String parentIdAt = category.getProperty("@parentId") != null
                    ? category.getProperty("@parentId").toString()
                    : null;

            int id = Integer.parseInt(idAt);
            Integer parentId = (parentIdAt != null && !parentIdAt.isEmpty())
                    ? Integer.parseInt(parentIdAt)
                    : null;

            String name = category.text();
            Map<String, Object> categoryMap = new HashMap<>();
            categoryMap.put("id", id);
            categoryMap.put("parentId", parentId);
            categoryMap.put("name", name);

            categories.add(categoryMap);
        }
        return categories;
    }

    public List<Map<String, Object>> getCurrencies() throws Exception {
        List<Map<String, Object>> currencies = new ArrayList<>();

        GPathResult xml = loadXml();
        GPathResult shopNode = (GPathResult) xml.getProperty("shop");
        GPathResult currenciesNode = (GPathResult) shopNode.getProperty("currencies");
        Iterable<?> currencyNodes = (Iterable<?>) currenciesNode.getProperty("currency");

        for (Object o : currencyNodes) {
            GPathResult currency = (GPathResult) o;

            String id = currency.getProperty("@id").toString();
            String rateStr = currency.getProperty("@rate").toString();

            double rate = Double.parseDouble(rateStr);

            Map<String, Object> currencyMap = new HashMap<>();
            currencyMap.put("id", id);
            currencyMap.put("rate", rate);

            currencies.add(currencyMap);
        }

        return currencies;
    }
}
