package com.example.myapp.data;

import android.content.Context;
import android.util.Log;

import com.example.myapp.model.UserLoginData;

import org.w3c.dom.*;
import javax.xml.parsers.*;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Singleton: Load assets/users.xml and provide login verification
 */
public class UserRepository {
    private static UserRepository instance;
    private final List<UserLoginData> users = new ArrayList<>();
    private boolean loaded = false;

    private UserRepository() {}

    public static UserRepository getInstance() {
        if (instance == null) instance = new UserRepository();
        return instance;
    }

    /** Parse XML when it is called for the first time */
    private void loadUsers(Context ctx) {
        if (loaded) return;                // Load only once
        try (InputStream is = ctx.getAssets().open("users.xml")) {
            DocumentBuilder builder = DocumentBuilderFactory
                    .newInstance().newDocumentBuilder();
            Document doc = builder.parse(is);
            NodeList list = doc.getElementsByTagName("user");
            for (int i = 0; i < list.getLength(); i++) {
                Element el = (Element) list.item(i);
                int id = Integer.parseInt(
                        el.getElementsByTagName("id").item(0).getTextContent());
                String uname = el.getElementsByTagName("username")
                        .item(0).getTextContent();
                String pwd   = el.getElementsByTagName("password")
                        .item(0).getTextContent();
                users.add(new UserLoginData(id, uname, pwd));
            }
            loaded = true;
            Log.d("UserRepository", "Loaded " + users.size() + " users.");
        } catch (Exception e) {
            Log.e("UserRepository", "loadUsers error", e);
        }
    }

    /** Verify the username/password */
    public boolean validateUser(Context ctx, String username, String password) {
        loadUsers(ctx);
        for (UserLoginData u : users) {
            if (u.getUsername().equalsIgnoreCase(username)
                    && u.getPassword().equals(password)) {
                return true;
            }
        }
        return false;
    }
}
