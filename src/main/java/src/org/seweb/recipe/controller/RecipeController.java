package src.org.seweb.recipe.controller;

import org.w3c.dom.Node;
import src.org.seweb.recipe.model.Recipe;
import src.org.seweb.recipe.model.User;
import src.org.seweb.recipe.service.RecipeService;
import src.org.seweb.recipe.service.UserService;
import jakarta.xml.bind.JAXBException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.xml.sax.SAXException;

import javax.swing.text.Document;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.File;
import java.io.IOException;
import java.util.*;

@Controller
public class RecipeController {

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private UserService userService;

    private static final List<String> CUISINES = Arrays.asList("Italian", "Asian", "Mexican", "French", "American", "Indian", "Mediterranean", "British");
    private static final List<String> DIFFICULTIES = Arrays.asList("Beginner", "Intermediate", "Advanced");

    @GetMapping("/")
    public String home(Model model) throws JAXBException {
        model.addAttribute("users", userService.getAllUsers());
        return "index";
    }

    @GetMapping("/recipes")
    @ResponseBody
    public String listRecipesXSL() throws TransformerException, ParserConfigurationException, IOException, SAXException, JAXBException {
        User firstUser = userService.getFirstUser();
        String userSkill = (firstUser != null) ? firstUser.getSkillLevel() : "";
        return recipeService.transformRecipesWithXSL(userSkill);
    }

    @GetMapping("/add-recipe")
    public String addRecipeForm(Model model) {
        model.addAttribute("recipe", new Recipe());
        model.addAttribute("cuisines", CUISINES);
        model.addAttribute("difficulties", DIFFICULTIES);
        return "add-recipe";
    }

    @PostMapping("/add-recipe")
    public String addRecipeSubmit(@ModelAttribute Recipe recipe, BindingResult result, Model model) throws JAXBException {
        if (recipe.getTitle() == null || recipe.getTitle().trim().isEmpty()) {
            result.rejectValue("title", "error.recipe", "Title is required");
        }
        if (recipe.getCuisines() == null || recipe.getCuisines().isEmpty()) {
            result.rejectValue("cuisines", "error.recipe", "At least one cuisine required");
        }
        if (recipe.getDifficulty() == null) {
            result.rejectValue("difficulty", "error.recipe", "Difficulty required");
        }
        if (result.hasErrors()) {
            model.addAttribute("cuisines", CUISINES);
            model.addAttribute("difficulties", DIFFICULTIES);
            return "add-recipe";
        }
        recipeService.saveRecipe(recipe);
        return "redirect:/recipes";
    }

    @GetMapping("/add-user")
    public String addUserForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("cuisines", CUISINES);
        model.addAttribute("skillLevels", DIFFICULTIES);
        return "add-user";
    }

    @PostMapping("/add-user")
    public String addUserSubmit(@ModelAttribute User user) throws JAXBException {
        userService.saveUser(user);
        return "redirect:/";
    }

    @GetMapping("/recommendations")
    public String recommendations(Model model) throws Exception {
        User firstUser = userService.getFirstUser();
        if (firstUser == null) {
            model.addAttribute("error", "No user found. Please add a user first.");
            return "recommendations";
        }

        // XPath for skill level
        String skillXPath = String.format("/recipes/recipe[difficulty='%s']", firstUser.getSkillLevel());
        List<Recipe> bySkill = recipeService.executeRecipeXPath(skillXPath);

        // XPath for skill + cuisine
        String skillAndCuisineXPath = String.format(
                "/recipes/recipe[difficulty='%s' and cuisines/cuisine='%s']",
                firstUser.getSkillLevel(), firstUser.getPreferredCuisine()
        );
        List<Recipe> bySkillAndCuisine = recipeService.executeRecipeXPath(skillAndCuisineXPath);

        model.addAttribute("user", firstUser);
        model.addAttribute("bySkill", bySkill);
        model.addAttribute("bySkillAndCuisine", bySkillAndCuisine);
        return "recommendations";
    }

    @GetMapping("/recipe/{id}")
    public String recipeDetail(@PathVariable int id, Model model) throws Exception {
        String xpath = String.format("/recipes/recipe[@id='%d']", id);
        Recipe recipe = recipeService.executeSingleRecipeXPath(xpath);
        model.addAttribute("recipe", recipe);
        return "recipe-detail";
    }

    @GetMapping("/recipes-by-cuisine")
    public String recipesByCuisineForm(Model model) {
        model.addAttribute("cuisines", CUISINES);
        model.addAttribute("selectedCuisine", "");
        model.addAttribute("recipes", new ArrayList<>());
        return "recipes-by-cuisine";
    }

    @PostMapping("/recipes-by-cuisine")
    public String recipesByCuisineResult(@RequestParam("cuisine") String cuisine, Model model) throws Exception {
        String xpath = String.format("/recipes/recipe[cuisines/cuisine='%s']", cuisine);
        List<Recipe> recipes = recipeService.executeRecipeXPath(xpath);
        model.addAttribute("cuisines", CUISINES);
        model.addAttribute("selectedCuisine", cuisine);
        model.addAttribute("recipes", recipes);
        return "recipes-by-cuisine";
    }

    @GetMapping("/init")
    @ResponseBody
    public String initData() throws IOException, JAXBException {
        // Delete existing files to force fresh scrape
        new File("./data/recipes.xml").delete();
        new File("./data/users.xml").delete();

        recipeService.initializeRecipes(20);
        if (userService.getAllUsers().isEmpty()) {
            User defaultUser = new User();
            defaultUser.setName("Ion");
            defaultUser.setSurname("Dud");
            defaultUser.setSkillLevel("Intermediate");
            defaultUser.setPreferredCuisine("Italian");
            userService.saveUser(defaultUser);
        }
        return "Data initialized with 20 scraped recipes and a default user.";
    }
}