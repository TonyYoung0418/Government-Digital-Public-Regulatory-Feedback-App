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
        String categoryName = e.getElementsByTagName("name").item(0).getTextContent();
        String imgName = e.getElementsByTagName("img_name").item(0).getTextContent();
        String description = e.getElementsByTagName("description").item(0).getTextContent();

        // Parse regulation IDs if available
        List<Integer> regulationIDs = new ArrayList<>();
        NodeList regulationIDElements = e.getElementsByTagName("regulation_id");
        for (int i = 0; i < regulationIDElements.getLength(); i++) {
            int regID = Integer.parseInt(regulationIDElements.item(i).getTextContent());
            regulationIDs.add(regID);
        }

        return new CategoryData(categoryID, categoryName, imgName, description, regulationIDs);
    }
}