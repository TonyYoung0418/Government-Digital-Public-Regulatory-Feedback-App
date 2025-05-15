package com.example.myapp.data;

import org.w3c.dom.Element;
import com.example.myapp.model.AdminData;

/**
 * Parses an XML element into an AdminData object, including admin-specific username, email, and credentials.
 *
 * Author: Feiran Wu u7896083
 */
public class AdminDataParser implements DataParser<AdminData> {

    /**
     * Parses an XML element into an AdminData object.
     *
     * @param e the XML element containing admin data
     * @return an AdminData instance
     */
    @Override
    public AdminData parse(Element e) {
        int accountID = Integer.parseInt(e.getElementsByTagName("id").item(0).getTextContent());
        String name = e.getElementsByTagName("username").item(0).getTextContent();
        String email = e.getElementsByTagName("email").item(0).getTextContent();
        String password = e.getElementsByTagName("password").item(0).getTextContent();

        return new AdminData(accountID, name, email, password);
    }
}