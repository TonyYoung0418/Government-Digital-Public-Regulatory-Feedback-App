public class CategoryService {
    private final CategoryRepository repo = CategoryRepository.getInstance();

    // search for all category
    public List<CategoryData> getAllCategories();

    // search the category by id
    public CategoryData getCategoryById(int categoryId);

    // create new category
    public void createCategory(CategoryData cat);

    // update new category
    public void updateCategory(CategoryData cat);

    // delete the category
    public void deleteCategory(int categoryId);

}
