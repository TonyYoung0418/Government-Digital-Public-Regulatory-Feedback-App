package com.example.myapp.data;

import org.w3c.dom.Element;
import com.example.myapp.model.UserLoginData;

/**
 * Parser to convert XML <user> elements into UserLoginData objects.
 */
public class UserLoginDataParser implements DataParser<UserLoginData> {
    @Override
    public UserLoginData parse(Element element) {
        int id = Integer.parseInt(
                element.getElementsByTagName("id").item(0).getTextContent()
        );
        String uname = element.getElementsByTagName("username").item(0).getTextContent();
        String pwd   = element.getElementsByTagName("password").item(0).getTextContent();
        return new UserLoginData(id, uname, pwd);
    }
}