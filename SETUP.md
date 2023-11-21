# setup

Setup development environment

- Pull this repo
- Install these things:
    - Intellij Idea Community
    - Install .env plugin ![imgs/dotenv-plugin.png](imgs/dotenv-plugin.png)
    - Create `dev.env` from `.env.example`, then follow the setup guide in the plugin homepage
      to make the application load `dev.env` file everytime running the application.
    - Add maven config in `~/.m2/settings.xml`
      ```xml
      <settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
                xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 https://maven.apache.org/xsd/settings-1.0.0.xsd">
          <servers>
              <server>
                  <id>parkngo-devops-nexus</id>
                  <username>xxx</username>
                  <password>yyy</password>
              </server>
          </servers>
      </settings>
      ```
