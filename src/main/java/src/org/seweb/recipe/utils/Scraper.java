package src.org.seweb.recipe.utils;

import src.org.seweb.recipe.model.Recipe;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;

@Component
public class Scraper {

    private static final String URL = "https://www.bbcgoodfood.com/recipes/collection/budget-autumn";
    private static final List<String> CUISINES = Arrays.asList("Italian", "Asian", "Mexican", "French", "American", "Indian", "Mediterranean", "British");
    private static final List<String> DIFFICULTIES = Arrays.asList("Beginner", "Intermediate", "Advanced");

    public List<Recipe> scrapeRecipes(int count) throws IOException {
        List<Recipe> recipes = new ArrayList<>();
        Document doc = Jsoup.connect(URL)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .get();

        Elements recipeElements = doc.select("h2.heading-2, h3.heading-3, a.link-title");
        if (recipeElements.isEmpty()) {
            recipeElements = doc.select("article a[href*='/recipes/']");
        }

        int id = 1;
        Random random = new Random();
        Set<String> seenTitles = new HashSet<>();

        for (Element el : recipeElements) {
            String title = el.text().trim();
            if (title.length() < 5 || seenTitles.contains(title)) continue;
            seenTitles.add(title);

            Recipe recipe = new Recipe();
            recipe.setId(id++);
            recipe.setTitle(title);

            List<String> cuisines = new ArrayList<>();
            cuisines.add(CUISINES.get(random.nextInt(CUISINES.size())));
            cuisines.add(CUISINES.get(random.nextInt(CUISINES.size())));
            recipe.setCuisines(cuisines);

            recipe.setDifficulty(DIFFICULTIES.get(random.nextInt(DIFFICULTIES.size())));

            recipes.add(recipe);
            if (recipes.size() >= count) break;
        }
        // If still not enough, generate dummy titles
        while (recipes.size() < count) {
            Recipe dummy = new Recipe();
            dummy.setId(id++);
            dummy.setTitle("Autumn Recipe " + recipes.size());
            dummy.setCuisines(Arrays.asList(CUISINES.get(random.nextInt(CUISINES.size())),
                    CUISINES.get(random.nextInt(CUISINES.size()))));
            dummy.setDifficulty(DIFFICULTIES.get(random.nextInt(DIFFICULTIES.size())));
            recipes.add(dummy);
        }
        return recipes;
    }
}