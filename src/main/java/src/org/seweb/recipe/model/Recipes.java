package src.org.seweb.recipe.model;

import jakarta.xml.bind.annotation.*;
import java.util.List;

@XmlRootElement(name = "recipes")
@XmlAccessorType(XmlAccessType.FIELD)
public class Recipes {
    @XmlElement(name = "recipe")
    private List<Recipe> recipes;

    public List<Recipe> getRecipes() { return recipes; }
    public void setRecipes(List<Recipe> recipes) { this.recipes = recipes; }
}