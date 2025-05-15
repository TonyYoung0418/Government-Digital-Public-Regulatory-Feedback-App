package com.example.myapp.data;

import org.w3c.dom.Element;
import com.example.myapp.model.AccountData;

/**
 * Parses an XML element into an AccountData object, extracting fields such as ID, name, email, and password.
 *
 * Author: Feiran Wu u7896083
 */
public class AccountDataParser implements DataParser<AccountData> {

    /**
     * Parses an XML element into an AccountData object.
     *
     * @param e the XML element representing account data
     * @return an AccountData instance
     */
    @Override
    public AccountData parse(Element e) {
        int accountID = Integer.parseInt(e.getElementsByTagName("id").item(0).getTextContent());
        String name = e.getElementsByTagName("name").item(0).getTextContent();
        String email = e.getElementsByTagName("email").item(0).getTextContent();
        String password = e.getElementsByTagName("password").item(0).getTextContent();

        return new AccountData(accountID, name, email, password);
    }
}