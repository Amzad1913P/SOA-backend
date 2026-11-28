\# SOA Backend – Microservices Architecture



\## 1. Project Overview



This project implements a Service-Oriented Architecture (SOA) using Spring Boot and Microservices. It is designed to demonstrate the development of modular, independent backend services that communicate through REST APIs.



The application follows a microservices-based architecture, where individual services manage specific business functionalities. An API Gateway handles request routing, while Eureka Server provides service discovery and registration.



\## 2. Technologies Used



\- Java

\- Spring Boot

\- Spring Cloud

\- Spring Cloud Netflix Eureka

\- Spring Cloud Gateway

\- RESTful APIs

\- Maven



\## 3. Project Structure



The backend application consists of the following modules:



| Module | Description |

|---|---|

| MS-API-GATEWAY | Handles incoming client requests and routes them to appropriate microservices. |

| MS-EUREKA-SERVER | Provides service registration and discovery. |

| ms-course | Manages course-related operations. |

| ms-enrol | Manages enrollment-related operations. |

| ms-payment | Handles payment-related operations. |

| ms1.1 | Additional microservice module. |



\## 4. Architecture



The application follows a distributed microservices architecture consisting of:



\- \*\*API Gateway:\*\* Acts as the single entry point for client requests.

\- \*\*Eureka Server:\*\* Maintains the registry of available microservices.

\- \*\*Independent Microservices:\*\* Handle individual business operations.

\- \*\*REST Communication:\*\* Enables communication between services through HTTP-based APIs.



\## 5. Prerequisites



Ensure that the following tools are installed:



\- Java Development Kit (JDK)

\- Apache Maven

\- Git

\- IntelliJ IDEA or Visual Studio Code



\## 6. Installation and Setup



\### Step 1: Clone the Repository



```bash

git clone https://github.com/Amzad1913P/SOA-backend.git

```



\### Step 2: Navigate to the Project Directory



```bash

cd SOA-backend

```



\### Step 3: Open the Project



Import the project into IntelliJ IDEA or Visual Studio Code.



\### Step 4: Build the Microservices



Navigate to each microservice directory containing the `pom.xml` file and execute:



```bash

mvn clean install

```



\## 7. Running the Application



Start the application components in the following order:



1\. Start the Eureka Server.

2\. Start the individual microservices.

3\. Start the API Gateway.



Ensure that the service ports and Eureka Server configurations are correctly specified in the respective application configuration files.



\## 8. Key Features



\- Implementation of Service-Oriented Architecture.

\- Microservices-based backend development.

\- Centralized request routing through API Gateway.

\- Service registration and discovery using Eureka.

\- Independent and modular service components.

\- RESTful communication between backend services.

\- Improved maintainability and scalability.



\## 9. Project Objective



The objective of this project is to understand and implement Service-Oriented Architecture principles using Spring Boot and Spring Cloud.



It demonstrates how multiple independent services can be integrated to develop a modular, scalable, and maintainable backend application.



\## 10. Author



\*\*Amzad\*\*



GitHub: \[Amzad1913P](https://github.com/Amzad1913P)



\---



\*\*Repository:\*\* \[SOA Backend](https://github.com/Amzad1913P/SOA-backend)

