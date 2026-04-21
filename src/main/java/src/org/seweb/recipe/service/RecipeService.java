package src.org.seweb.recipe.service;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;
import org.springframework.core.io.ClassPathResource;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import src.org.seweb.recipe.model.Recipe;
import src.org.seweb.recipe.model.Recipes;
import src.org.seweb.recipe.utils.Scraper;
import src.org.seweb.recipe.utils.XmlUtils;
import jakarta.xml.bind.JAXBException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecipeService {

    @Autowired
    private XmlUtils xmlUtils;

    @Autowired
    private Scraper scraper;

    public List<Recipe> getAllRecipes() throws JAXBException {
        Recipes recipes = xmlUtils.readRecipes();
        return recipes.getRecipes() != null ? recipes.getRecipes() : new ArrayList<>();
    }

    public void saveRecipe(Recipe recipe) throws JAXBException {
        Recipes recipes = xmlUtils.readRecipes();
        if (recipes.getRecipes() == null) {
            recipes.setRecipes(new ArrayList<>());
        }
        int maxId = recipes.getRecipes().stream().mapToInt(Recipe::getId).max().orElse(0);
        recipe.setId(maxId + 1);
        recipes.getRecipes().add(recipe);
        xmlUtils.writeRecipes(recipes);
    }

    public void initializeRecipes(int count) throws IOException, JAXBException {
        Recipes existing = xmlUtils.readRecipes();
        if (existing.getRecipes() != null && existing.getRecipes().size() >= count) return;

        List<Recipe> scraped = scraper.scrapeRecipes(count);
        Recipes recipes = new Recipes();
        recipes.setRecipes(scraped);
        xmlUtils.writeRecipes(recipes);
    }

    public List<Recipe> recommendBySkillLevel(String skillLevel) throws JAXBException {
        List<Recipe> all = getAllRecipes();
        return all.stream()
                .filter(r -> r.getDifficulty().equalsIgnoreCase(skillLevel))
                .collect(Collectors.toList());
    }

    public List<Recipe> recommendBySkillAndCuisine(String skillLevel, String preferredCuisine) throws JAXBException {
        List<Recipe> all = getAllRecipes();
        return all.stream()
                .filter(r -> r.getDifficulty().equalsIgnoreCase(skillLevel) &&
                        r.getCuisines().stream().anyMatch(c -> c.equalsIgnoreCase(preferredCuisine)))
                .collect(Collectors.toList());
    }

    public Recipe getRecipeById(int id) throws JAXBException {
        List<Recipe> all = getAllRecipes();
        return all.stream().filter(r -> r.getId() == id).findFirst().orElse(null);
    }

    public List<Recipe> getRecipesByCuisine(String cuisine) throws JAXBException {
        List<Recipe> all = getAllRecipes();
        return all.stream()
                .filter(r -> r.getCuisines().stream().anyMatch(c -> c.equalsIgnoreCase(cuisine)))
                .collect(Collectors.toList());
    }

    public String transformRecipesWithXSL(String userSkill) throws TransformerException, ParserConfigurationException, IOException, SAXException {
        Document document = xmlUtils.loadRecipesDocument();
        TransformerFactory factory = TransformerFactory.newInstance();
        ClassPathResource xslResource = new ClassPathResource("xsl/recipes.xsl");
        Source xslt = new StreamSource(xslResource.getInputStream());
        Transformer transformer = factory.newTransformer(xslt);

        // Pass parameter and ensure it's a string
        transformer.setParameter("userSkill", userSkill != null ? userSkill : "");

        DOMSource source = new DOMSource(document);
        StringWriter writer = new StringWriter();
        StreamResult result = new StreamResult(writer);
        transformer.transform(source, result);
        return writer.toString();
    }

    private Recipe unmarshalRecipeNode(Node recipeNode) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(Recipe.class);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        return (Recipe) unmarshaller.unmarshal(recipeNode);
    }

    public List<Recipe> executeRecipeXPath(String expression) throws Exception {
        NodeList nodeList = xmlUtils.executeXPathForNodeList(expression);
        List<Recipe> recipes = new ArrayList<>();
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            recipes.add(unmarshalRecipeNode(node));
        }
        return recipes;
    }

    public Recipe executeSingleRecipeXPath(String expression) throws Exception {
        NodeList nodeList = xmlUtils.executeXPathForNodeList(expression);
        if (nodeList.getLength() > 0) {
            return unmarshalRecipeNode(nodeList.item(0));
        }
        return null;
    }
}