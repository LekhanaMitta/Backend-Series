---
layout: default
title: "Day 1: Spring Boot Basics"
---

{% raw %}

In this chapter you will build and run your first Spring Boot application. You will start with the ideas behind Spring, set up your tools, generate a project, and finish with a working web endpoint that you can open in a browser. The project is called `task-api`, and later chapters will grow it into a complete Task Tracker.

**By the end of this chapter, you will be able to:**

- Explain what Spring is and what Spring Boot adds to it
- Install and check the tools you need
- Generate a Spring Boot project and find your way around its files
- Describe starters, auto-configuration and embedded Tomcat
- Explain beans and dependency injection
- Write, run and test a simple web endpoint

**Before you start:** you should be able to read basic Java, including classes, methods and constructors. No Spring experience is needed.

## Contents

1. [Spring and Spring Boot](#1-spring-and-spring-boot)
2. [Setting up your tools](#2-setting-up-your-tools)
3. [Generating a project](#3-generating-a-project)
4. [A tour of the project](#4-a-tour-of-the-project)
5. [How Spring Boot does the setup](#5-how-spring-boot-does-the-setup)
6. [Beans and dependency injection](#6-beans-and-dependency-injection)
7. [Writing your first endpoint](#7-writing-your-first-endpoint)
8. [Running the application](#8-running-the-application)
9. [Chapter summary](#chapter-summary)
10. [Key terms](#key-terms)
11. [Review questions](#review-questions)

---

## 1. Spring and Spring Boot

### 1.1 What is Spring?

**Spring is a toolkit for building Java applications.** Most backend applications need the same things: handling web requests, talking to a database, and security. Spring provides ready-made code for these jobs, so you can focus on what your application actually does.

Its core idea is that Spring creates and connects your objects for you. Suppose a `TaskController` needs a `TaskService`. Without Spring, you create both objects yourself:

```java
TaskService service = new TaskService();
TaskController controller = new TaskController(service);
```

With Spring, the class only states what it needs:

```java
@RestController
class TaskController {
    private final TaskService service;

    TaskController(TaskService service) {
        this.service = service;
    }
}
```

As long as `TaskService` is also marked for Spring to manage, for example with `@Service`, Spring creates both objects and passes one to the other. This is called **dependency injection**, and Section 6 covers it in detail.

> **Note:** These two snippets only illustrate the idea. You don't need to type them in.

### 1.2 What does Spring Boot add?

Spring is powerful, but setting it up used to take a lot of work. You had to pick library versions that worked together, write configuration, and install a separate web server. **Spring Boot is Spring with most of that setup done for you.**

| Job | Spring alone | With Spring Boot |
|---|---|---|
| Libraries | You pick each one and match versions | One "starter" brings a matching set |
| Configuration | You write most of it | Sensible defaults, which you can change |
| Web server | You usually set it up separately | Built in |
| Running the app | Often packaged and deployed to a server | Run it like a normal Java program |

### 1.3 An analogy

Think of making a pizza:

- **Plain Java:** you make everything from scratch, even the dough.
- **Spring:** you get good ingredients, but you prepare and combine them.
- **Spring Boot:** you get a pizza kit with everything measured, so you just add your toppings.

Your toppings are your own code. Spring Boot doesn't replace Spring. It sits on top of it, so you are using Spring the whole time.

> **Key idea:** Spring helps you build Java applications. Spring Boot helps you get started with Spring quickly, by handling most of the setup.

---

## 2. Setting up your tools

### 2.1 What you need

| Tool | What it does |
|---|---|
| **JDK** (Java Development Kit) | Compiles and runs your Java code |
| **Git** | Saves versions of your code and sends them to GitHub |
| **Code editor** | Where you write code: IntelliJ IDEA, or VS Code with the Java extensions |

You don't need to install Maven or Tomcat. Your project will include a small script called `mvnw` that downloads Maven for you, and Spring Boot has Tomcat built in.

### 2.2 Choosing a Java version

This chapter uses **Java 21**, a long-term support version. The Spring Boot 4.1 line works with Java 17 through 26, so if you already have one of those, you can keep it. The [Spring Boot system requirements](https://docs.spring.io/spring-boot/system-requirements.html) page lists the supported versions.

> **Note:** The screenshots in this chapter were taken with Java 25 installed, while the project is set to Java 21. This works because a newer JDK can compile code for an older Java version.

### 2.3 Checking what you already have

Open a terminal and run:

```bash
java -version
javac -version
git --version
```

The `java` command runs programs, and `javac` compiles them. If `java` works but `javac` doesn't, your terminal can't find a full JDK, so install one using the next step.

### 2.4 Installing what's missing

**Windows (PowerShell)**

```powershell
winget install EclipseAdoptium.Temurin.21.JDK
winget install Git.Git
```

**Mac (needs Homebrew)**

```bash
brew install --cask temurin@21
brew install git
```

**Ubuntu/Debian Linux**

```bash
sudo apt update
sudo apt install openjdk-21-jdk git
```

Close the terminal, open a new one, and run the three version commands again. You should see something like this, though your exact numbers will differ:

```
openjdk version "21.0.x"
javac 21.0.x
git version 2.x.x
```

![Terminal showing the versions of java, javac and git](images/tool-versions.jpeg)

*Figure 2.1: All three tools are installed and working.*

### 2.5 Introducing yourself to Git

Git puts your name and email on every commit. Use the email from your GitHub account:

```bash
git config --global user.name "Your Name"
git config --global user.email "you@example.com"
```

> **Note:** This email is visible in public repositories. To keep yours private, use the `noreply` address from GitHub's email settings.

### 2.6 Troubleshooting

| Problem | What to do |
|---|---|
| "command not found" or "not recognized" | Open a new terminal first. If it still fails, the tool isn't installed or isn't on your `PATH`, the list of folders your computer searches for commands. |
| An old Java version shows up | You have more than one installed, and the old one is found first. Point `JAVA_HOME` and `PATH` to the new one. |

> **Key idea:** To start with Spring Boot, you only need a JDK, Git and a code editor. Maven comes with the project, and the web server comes with Spring Boot.

**Checkpoint:** all three commands print a version, and Java is 17 or higher.

---

## 3. Generating a project

**Spring Initializr**, at [start.spring.io](https://start.spring.io), is a website that builds an empty Spring Boot project for you. You fill in a short form and download a ready-to-run project as a zip file.

### 3.1 Filling in the form

| Field | Choose | What it means |
|---|---|---|
| Project | **Maven** | The tool that downloads libraries and builds your app |
| Language | **Java** | The language you'll write in |
| Spring Boot | **The version already selected** | Avoid any marked SNAPSHOT, M or RC, as they aren't final |
| Group | `com.example` | Who owns the project, usually a reversed web address |
| Artifact | `task-api` | The project's name |
| Name | `task-api` | Used to name your main class |
| Package name | `com.example.taskapi` | The folder path for your Java code |
| Packaging | **Jar** | Bundles your app into one runnable file |
| Configuration | **Properties** | The format of your settings file |
| Java | **21** | Match the version you installed |

> **Watch out:** Check the package name before moving on. Java packages can't contain hyphens, so type `taskapi` as one word.

### 3.2 Adding a dependency

A **dependency** is a library your project uses. This chapter needs only one:

1. Click **Add Dependencies**.
2. Search for **Spring Web**.
3. Select it.

Spring Web gives you what you need to build REST APIs, including the built-in Tomcat server. The database libraries come on Day 3.

### 3.3 Downloading and opening the project

1. Click **Generate** to download `task-api.zip`.
2. Unzip it somewhere easy to find, such as a `projects` folder.
3. In your editor, open the `task-api` folder that contains `pom.xml`.
4. Wait while the editor downloads the libraries, which can take a few minutes the first time.

### 3.4 Checking that it works

Open a terminal in the `task-api` folder and run:

```bash
# Mac/Linux
./mvnw clean compile

# Windows PowerShell
.\mvnw.cmd clean compile
```

The first run downloads Maven and your libraries, so it is slow. You want to see:

```
BUILD SUCCESS
```

![Terminal showing BUILD SUCCESS after running clean compile](images/build-success.jpeg)

*Figure 3.1: The first successful build. "release 21" is the Java version set in the project.*

### 3.5 Shortcut: generating from the terminal

On Mac or Linux, these commands create the same project without the website:

```bash
curl https://start.spring.io/starter.zip \
  -d type=maven-project -d language=java -d javaVersion=21 \
  -d groupId=com.example -d artifactId=task-api -d name=task-api \
  -d packageName=com.example.taskapi -d dependencies=web \
  -o task-api.zip

unzip task-api.zip -d task-api
```

### 3.6 Troubleshooting

| Problem | What to do |
|---|---|
| "No such file" or "not recognized" | You're in the wrong folder. Move to the one containing `pom.xml`. |
| "Permission denied" on Mac/Linux | Run `chmod +x mvnw`, then try again. |
| "release version 21 not supported" | Maven is using an older JDK. Check the version with `./mvnw -version`, then fix `JAVA_HOME`. |

> **Key idea:** Spring Initializr gives you a working Spring Boot project in under a minute. Choose Maven, Java and Spring Web, then click Generate.

**Checkpoint:** the project is open in your editor, and you see `BUILD SUCCESS`.

---

## 4. A tour of the project

There are a lot of files, but you'll mostly work in three places: `pom.xml`, `src/main/java` and `application.properties`.

```
task-api/
├── pom.xml                          ← libraries and build settings
├── mvnw, mvnw.cmd                   ← scripts that run Maven
├── .mvn/                            ← settings for those scripts
├── .gitignore                       ← files Git should skip
├── src/
│   ├── main/
│   │   ├── java/com/example/taskapi/
│   │   │   └── TaskApiApplication.java   ← the app starts here
│   │   └── resources/
│   │       ├── application.properties    ← your app's settings
│   │       ├── static/                   ← images, CSS (not used here)
│   │       └── templates/                ← HTML pages (not used here)
│   └── test/java/                   ← your tests
└── target/                          ← build output, created by Maven
```

### 4.1 `pom.xml`: the shopping list

This file tells Maven what your project needs. Its main parts are:

- **`<parent>`** sets your Spring Boot version and picks library versions that work together.
- **`<properties>`** holds your Java version.
- **`<dependencies>`** lists the libraries you use.
- **`<build>`** includes the plugin that runs and packages your app.

Here is the dependency you added in Section 3:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webmvc</artifactId>
</dependency>
```

There's no version number, because the parent handles it.

> **Note:** In Spring Boot 3 projects, this dependency is called `spring-boot-starter-web`, so you'll see that name in older tutorials.

### 4.2 `src/main/java`: your code

This folder has one file for now, and it is where your app starts:

```java
@SpringBootApplication
public class TaskApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskApiApplication.class, args);
    }
}
```

- **`main`** is the normal starting point of a Java program.
- **`SpringApplication.run`** starts Spring and the web server.
- **`@SpringBootApplication`** turns on automatic setup and tells Spring to look for your classes.

> **Watch out:** Put your classes in `com.example.taskapi` or a folder inside it. By default, Spring only looks there, so it won't find classes placed elsewhere.

### 4.3 `application.properties`: the settings

Each line is a `name=value` pair. The file starts with just one:

```properties
spring.application.name=task-api
```

You can change how the app behaves here without touching Java code. For example, `server.port=8081` would make it run on port 8081 instead of the default 8080. On Day 4, your database settings will go here too.

### 4.4 What to leave alone

- **`target/`**: Maven recreates this folder, so never edit it or commit it. The `.gitignore` file already skips it.
- **`mvnw`, `mvnw.cmd` and `.mvn/`**: don't edit these, but do commit them so others can build your project.

### 4.5 Exercise

1. Find your Java version in `pom.xml`.
2. Open `TaskApiApplication.java` and find the `main` method.
3. Run `./mvnw clean` (`.\mvnw.cmd clean` on Windows) and watch `target/` disappear.
4. Run `./mvnw compile` (`.\mvnw.cmd compile` on Windows) and watch it come back.

> **Key idea:** `pom.xml` says what your app needs, `src/main/java` says what it does, and `application.properties` says how it's configured.

---

## 5. How Spring Boot does the setup

Three ideas do most of the setup work you would otherwise do yourself:

| Idea | Question it answers |
|---|---|
| **Starters** | Which libraries do I need? |
| **Auto-configuration** | How should they be set up? |
| **Embedded Tomcat** | Where does my app run? |

### 5.1 Starters: libraries in a bundle

A **starter** is one dependency that brings in a group of related libraries. You added only Spring Web, which put `spring-boot-starter-webmvc` in your `pom.xml`. That one entry brings in:

- **Spring MVC**, which handles web requests
- **Jackson**, which converts Java objects to JSON and back
- **Tomcat**, the web server
- **Logging**, which prints messages to your terminal

It's like ordering a combo meal instead of each item separately.

### 5.2 Auto-configuration: setup by detection

When your app starts, Spring Boot checks which libraries are present and sets them up with sensible defaults:

- It finds Spring MVC and Tomcat, so it sets up a web app on port 8080.
- It finds Jackson, so it sets up JSON conversion.
- On Day 3, it will find H2 and JPA, so it will set up a database connection.

**Your choices come first.** Set `server.port=8081`, and Spring Boot uses that instead of 8080. In most cases, if you define your own version of something, the default steps aside.

All of this is switched on by `@SpringBootApplication`, which you saw in Section 4.2.

### 5.3 Embedded Tomcat: the server inside your app

A **web server** listens for requests, such as someone opening a URL, and passes them to your code. Tomcat is a popular one for Java.

- **The older way:** install Tomcat, package your app, then copy the app into Tomcat.
- **With Spring Boot:** Tomcat is a library inside your app, so starting the app starts the server.

This also makes Day 6 easier: your Docker image will only need Java and your app, with no separate server to install.

### 5.4 How they work together

1. You add **one starter**.
2. It brings in the **libraries**, including Tomcat.
3. **Auto-configuration** sets them up when the app starts.
4. **Tomcat** starts and waits for requests.
5. You only write **your own code**.

### 5.5 Exercise

See everything your starter brought in:

```bash
# Mac/Linux
./mvnw dependency:tree

# Windows PowerShell
.\mvnw.cmd dependency:tree
```

Look for `tomcat-embed-core`, `spring-webmvc` and `jackson` in the output. You never added any of them yourself.

> **Key idea:** Starters bring the libraries, auto-configuration sets them up, and embedded Tomcat runs the app.

---

## 6. Beans and dependency injection

### 6.1 The ideas

- A **bean** is an object that Spring creates and manages for you.
- A **dependency**, in this section, is something a class needs to do its job. The word is also used for libraries, as in Section 3.2.
- **Dependency injection** means Spring hands a class what it needs, so the class doesn't create it.

Think of a restaurant. The chef doesn't go out to buy tomatoes, because the kitchen manager supplies them. Your class is the chef, the tomatoes are the dependency, and Spring is the manager.

### 6.2 A small example

Create both of these files in `src/main/java/com/example/taskapi/`.

The first, `GreetingService.java`, creates the message:

```java
package com.example.taskapi;

import org.springframework.stereotype.Service;

@Service
public class GreetingService {
    public String greet() {
        return "Hello from Spring Boot!";
    }
}
```

The second, `StartupMessage.java`, needs that service to print the message:

```java
package com.example.taskapi;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupMessage implements CommandLineRunner {
    private final GreetingService greetingService;

    public StartupMessage(GreetingService greetingService) {
        this.greetingService = greetingService;
    }

    @Override
    public void run(String... args) {
        System.out.println(greetingService.greet());
    }
}
```

`CommandLineRunner` just means "run this once when the app starts." Notice that you never write `new GreetingService()`.

### 6.3 What Spring does

1. It scans your package and finds `@Service` and `@Component`.
2. It sees that `StartupMessage` needs a `GreetingService`.
3. It creates the `GreetingService` bean first.
4. It passes that bean into the `StartupMessage` constructor.

### 6.4 Labels that create beans

These labels are called **annotations**. Each one tells Spring to manage the class it is placed on:

| Annotation | Use it for |
|---|---|
| `@Component` | Any general class |
| `@Service` | Business logic |
| `@Repository` | Database access (Day 3) |
| `@RestController` | Web endpoints (Section 7) |

### 6.5 Why not just use `new`?

- **Easier changes:** if `GreetingService` later needs a database, `StartupMessage` stays the same.
- **Easier testing:** you can pass in a fake version.
- **Sharing:** by default, Spring creates one object and reuses it everywhere.

### 6.6 Exercise: break it and fix it

1. Run the app with `./mvnw spring-boot:run` (`.\mvnw.cmd spring-boot:run` on Windows).
2. Find `Hello from Spring Boot!` in the output, then press **Ctrl+C** to stop.
3. Remove `@Service` from `GreetingService` and run it again.

This time it fails with a message like:

```
Parameter 0 of constructor in com.example.taskapi.StartupMessage
required a bean of type 'com.example.taskapi.GreetingService'
that could not be found.
```

This is a common beginner error. It usually means you forgot an annotation or put the class outside your main package. **Put `@Service` back** before moving on.

> **Key idea:** A bean is an object Spring manages. Dependency injection is Spring giving that object to the classes that need it.

---

## 7. Writing your first endpoint

An **endpoint** is a URL that your app responds to. When someone opens `/hello`, Spring runs one of your Java methods and sends back what it returns.

### 7.1 The controller

Create `HelloController.java` in `src/main/java/com/example/taskapi/`:

```java
package com.example.taskapi;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    private final GreetingService greetingService;

    public HelloController(GreetingService greetingService) {
        this.greetingService = greetingService;
    }

    @GetMapping("/hello")
    public String hello() {
        return greetingService.greet();
    }
}
```

- **`@RestController`** makes this class a bean that handles web requests. Whatever its methods return is sent back as the response.
- **The constructor** receives `GreetingService` from Spring, just like in Section 6.
- **`@GetMapping("/hello")`** means "run this method when a GET request arrives for `/hello`."

**GET** is the type of request used to read something. It's what your browser sends when you type in a URL. The other types, POST, PUT and DELETE, come on Day 2.

### 7.2 What happens when someone opens `/hello`

1. The browser sends `GET /hello`.
2. Tomcat receives the request.
3. Spring finds the method marked `@GetMapping("/hello")`.
4. That method asks `GreetingService` for the message.
5. The text goes back to the browser.

The controller handles the web request, and the service does the work. You'll use this same split for the Task API on Day 2.

### 7.3 Taking input from the URL

Endpoints can also take input. Add this import at the top of `HelloController`:

```java
import org.springframework.web.bind.annotation.PathVariable;
```

Then add this method inside the class, below `hello()`:

```java
@GetMapping("/hello/{name}")
public String helloName(@PathVariable String name) {
    return "Hello " + name + "!";
}
```

`{name}` is a placeholder, and `@PathVariable` puts its value into your method. So `/hello/Sam` returns `Hello Sam!`. On Day 2 you'll use the same idea to fetch one task with `/tasks/1`.

### 7.4 Checking that it compiles

```bash
# Mac/Linux
./mvnw compile

# Windows PowerShell
.\mvnw.cmd compile
```

### 7.5 Troubleshooting

| Problem | What to do |
|---|---|
| "cannot find symbol" | An import is missing. |
| "Ambiguous mapping" at startup | Two methods use the same path. Change one of them. |
| 404 when you open the URL | Check the spelling of the path, and that the class is in `com.example.taskapi`. |

> **Key idea:** `@RestController` says "this class answers web requests." `@GetMapping` says which URL each method answers.

**Checkpoint:** you see `BUILD SUCCESS` with both endpoints in place.

---

## 8. Running the application

### 8.1 Starting it

In the `task-api` folder, run:

```bash
# Mac/Linux
./mvnw spring-boot:run

# Windows PowerShell
.\mvnw.cmd spring-boot:run
```

This compiles your code and starts the app. The terminal stays busy while it runs, which is normal.

### 8.2 Reading the output

Look for lines like these. Yours will have extra details, such as times:

```
Tomcat started on port 8080 (http) with context path '/'
Started TaskApiApplication in 1.8 seconds
Hello from Spring Boot!
```

- **Line 1:** the built-in web server is ready.
- **Line 2:** your app has finished starting.
- **Line 3:** your `StartupMessage` from Section 6 ran.

### 8.3 Opening it in your browser

| URL | You should see |
|---|---|
| `http://localhost:8080/hello` | `Hello from Spring Boot!` |
| `http://localhost:8080/hello/Sam` | `Hello Sam!` |
| `http://localhost:8080/` | An error page with status 404 |

![Browser showing Hello from Spring Boot! at localhost:8080/hello](images/hello-browser.png)

*Figure 8.1: The first endpoint, `/hello`.*

The second endpoint works with any name, even one with a space. The browser shows the space as `%20`, because URLs can't contain spaces, and Spring turns it back into a space for you.

![Browser showing Hello John Doe! at localhost:8080/hello/John%20Doe](images/hello-name-browser.png)

*Figure 8.2: Passing a name in the URL.*

The 404 at `/` is expected, because you haven't written an endpoint for it. Spring Boot shows its default error page, called the Whitelabel Error Page.

![Browser showing the Whitelabel Error Page with status 404](images/error-404-browser.png)

*Figure 8.3: The default error page for a URL with no endpoint.*

In these URLs, **`localhost`** means your own computer, and **`8080`** is the port, like a door number, where your app is listening.

### 8.4 Calling it from the terminal

Leave the app running, open a **second terminal**, and run:

```bash
# Mac/Linux
curl -i http://localhost:8080/hello

# Windows PowerShell
curl.exe -i http://localhost:8080/hello
```

The `-i` option also shows the response details. The first line should include `200`, the status code for success.

![Terminal showing curl responses with status 200, 200 and 404](images/curl-output.png)

*Figure 8.4: Calling three URLs with `curl`. The first two return 200, and `/` returns 404.*

Look at the `Content-Type` of the 404 response: it is `application/json`, not a web page. Spring Boot sends an HTML error page to browsers and JSON to tools like `curl`.

You'll use `curl` a lot on Day 2, because typing a URL into a browser only sends GET requests.

### 8.5 Exercise: make a change

1. Change the message in `GreetingService`.
2. Refresh the browser. You'll still see the old message.
3. Press **Ctrl+C** in the first terminal to stop the app.
4. Start it again and refresh to see the new message.

The running app uses the code it started with, so **restart after each change**.

### 8.6 Troubleshooting

| Problem | What to do |
|---|---|
| "Port 8080 was already in use" | Another program, often an earlier run of your app, is using it. Stop that one, or add `server.port=8081` to `application.properties` and use 8081 in your URLs. |
| "This site can't be reached" | The app isn't running. Check the terminal for errors. |
| 404 on `/hello` | Check the path in `@GetMapping`, then restart. |

> **Key idea:** One command starts everything: `./mvnw spring-boot:run`. Then open `localhost:8080/hello` to see your first endpoint.

**Checkpoint:** both `/hello` URLs work, and you've seen your changed message.

---

## Chapter summary

- **Spring** is a toolkit for building Java applications, and **Spring Boot** handles most of its setup.
- You need only a JDK, Git and a code editor. Maven comes with the project.
- **Spring Initializr** generates a ready-to-run project.
- You'll mostly work in `pom.xml`, `src/main/java` and `application.properties`.
- **Starters** bring libraries, **auto-configuration** sets them up, and **embedded Tomcat** runs the app.
- Spring creates **beans** and passes them to the classes that need them.
- `@RestController` and `@GetMapping` turn a Java method into a web endpoint.

### Commands used in this chapter

On Windows PowerShell, replace `./mvnw` with `.\mvnw.cmd`.

| Command | What it does |
|---|---|
| `java -version` | Shows your Java version |
| `./mvnw clean` | Deletes the `target/` folder |
| `./mvnw compile` | Compiles your code |
| `./mvnw dependency:tree` | Lists every library in your project |
| `./mvnw spring-boot:run` | Starts the app |
| `curl -i <url>` | Calls an endpoint and shows the response details |

## Key terms

| Term | Meaning |
|---|---|
| **Annotation** | A label starting with `@` that tells Spring how to treat a class or method |
| **Auto-configuration** | Spring Boot setting up libraries it finds in your project |
| **Bean** | An object that Spring creates and manages |
| **Dependency** | A library your project uses, or an object a class needs |
| **Dependency injection** | Spring passing a class the objects it needs |
| **Endpoint** | A URL your app responds to |
| **Port** | The numbered "door" where an app listens for requests |
| **Starter** | One dependency that brings in a group of related libraries |
| **Tomcat** | The web server built into your app |

## Review questions

1. Why would someone choose Spring Boot over Spring alone?
2. Why does the web starter in `pom.xml` have no version number?
3. You never installed Tomcat. Where did it come from?
4. What happens if you remove `@Service` from `GreetingService`, and why?
5. What does `/hello/Sam` return, and which annotation makes that possible?
6. You changed a message, but the browser still shows the old one. What did you forget?

### Answers

1. Spring Boot handles most of the setup: matching libraries, default configuration and a built-in web server.
2. The `<parent>` section picks a version that works with your Spring Boot version.
3. The web starter brought it in as a library.
4. The app fails to start. Spring no longer creates a `GreetingService` bean, so it can't give one to the classes that need it.
5. It returns `Hello Sam!`. `@PathVariable` passes the value from the URL into the method.
6. To restart the app.

---

**Next, Day 2: Building a CRUD REST API.** You'll create, read, update and delete tasks using the same controller and service pattern.

{% endraw %}
