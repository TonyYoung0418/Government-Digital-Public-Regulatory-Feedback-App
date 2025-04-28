package com.example.myapp.data;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import com.example.myapp.model.CategoryData;

import java.util.ArrayList;
import java.util.List;

/**
 * Parser implementation to convert an XML element into a CategoryData instance.
 */
public class CategoryDataParser implements DataParser<CategoryData> {
    @Override
    public CategoryData parse(Element e) {
        int categoryID = Integer.parseInt(e.getElementsByTagName("id").item(0).getTextContent());
        String categoryName = e.getElementsByTagName("categoryName").item(0).getTextContent();
        String imgName = e.getElementsByTagName("imgName").item(0).getTextContent();
        String description = e.getElementsByTagName("description").item(0).getTextContent();

        return new CategoryData(categoryID, categoryName, imgName, description);
    }
}