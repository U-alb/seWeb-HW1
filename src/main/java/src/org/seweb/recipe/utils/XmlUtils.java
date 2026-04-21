package src.org.seweb.recipe.utils;

import org.w3c.dom.NodeList;
import src.org.seweb.recipe.model.Recipes;
import src.org.seweb.recipe.model.Users;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.*;
import java.io.*;

@Component
public class XmlUtils {

    private static final String DATA_DIR = "./data/";
    private static final String RECIPES_XML_PATH = DATA_DIR + "recipes.xml";
    private static final String USERS_XML_PATH = DATA_DIR + "users.xml";
    private static final String RECIPES_XSD_PATH = "src/main/resources/data/recipes.xsd";

    public XmlUtils() {
        new File(DATA_DIR).mkdirs();
    }

    public Recipes readRecipes() throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(Recipes.class);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        File file = new File(RECIPES_XML_PATH);
        if (!file.exists()) {
            Recipes recipes = new Recipes();
            recipes.setRecipes(new java.util.ArrayList<>());
            return recipes;
        }
        return (Recipes) unmarshaller.unmarshal(file);
    }

    public void writeRecipes(Recipes recipes) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(Recipes.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        marshaller.marshal(recipes, new File(RECIPES_XML_PATH));
    }

    public Users readUsers() throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(Users.class);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        File file = new File(USERS_XML_PATH);
        if (!file.exists()) {
            Users users = new Users();
            users.setUsers(new java.util.ArrayList<>());
            return users;
        }
        return (Users) unmarshaller.unmarshal(file);
    }

    public void writeUsers(Users users) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(Users.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        marshaller.marshal(users, new File(USERS_XML_PATH));
    }

    public Document loadRecipesDocument() throws ParserConfigurationException, IOException, SAXException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        File file = new File(RECIPES_XML_PATH);
        if (!file.exists()) {
            // Create empty document
            Document doc = builder.newDocument();
            doc.appendChild(doc.createElement("recipes"));
            return doc;
        }
        return builder.parse(file);
    }

    public NodeList executeXPathForNodeList(String expression) throws XPathExpressionException, ParserConfigurationException, IOException, SAXException {
        Document document = loadRecipesDocument();
        XPathFactory xpathFactory = XPathFactory.newInstance();
        XPath xpath = xpathFactory.newXPath();
        XPathExpression expr = xpath.compile(expression);
        return (NodeList) expr.evaluate(document, XPathConstants.NODESET);
    }
}