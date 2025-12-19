package DataProvider;

import MyClass.*;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.time.ZonedDateTime;
import java.util.LinkedHashSet;

/**
 * Класс для сохранения и загрузки данных (коллекции объектов MyClass и значения lastId)
 * в файл и из файла с использованием механизма сериализации Java.
 */
public class DataProvider {

    public LinkedHashSet<MyClass> Load(String fileName) {
        LinkedHashSet<MyClass> collection = new LinkedHashSet<>();
        try {
            File file = new File(fileName);
            if (!file.exists()) {
                System.out.println("Файл " + fileName + " не существует. Будет создана новая коллекция.");
                return collection;
            }

            /** Парсинг XML:
             Создаёт парсер XML
             Загружает и анализирует файл
             Получает корневой элемент документа **/
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(file);

            Element root = doc.getDocumentElement();

            /** Находит элемент lastId в XML
             Устанавливает статическое поле lastId в классе MyClass **/
            NodeList lastIdNodes = root.getElementsByTagName("lastId");
            if (lastIdNodes.getLength() > 0) {
                int lastId = Integer.parseInt(lastIdNodes.item(0).getTextContent());
                MyClass.setlastId(lastId);
            }

            /** Загрузка коллекции
             * Находит все элементы item внутри collection
             * Для каждого элемента создаёт новый объект MyClass **/
            NodeList collectionNodes = root.getElementsByTagName("collection");
            if (collectionNodes.getLength() > 0) {
                NodeList itemNodes = ((Element)collectionNodes.item(0)).getElementsByTagName("item");

                for (int i = 0; i < itemNodes.getLength(); i++) {
                    Node itemNode = itemNodes.item(i);
                    if (itemNode.getNodeType() == Node.ELEMENT_NODE) {
                        Element itemElement = (Element) itemNode;

                        // Чтение полей объекта
                        int id = Integer.parseInt(getElementText(itemElement, "id"));
                        String name = getElementText(itemElement, "name");
                        // ... добавьте чтение остальных полей ...

                        // Создание объекта и добавление в коллекцию
                        MyClass myObject = new MyClass();
                        myObject.setId(id);
                        myObject.setName(name);

                        myObject.setId(Integer.parseInt(getElementText(itemElement, "id")));
                        myObject.setName(getElementText(itemElement, "name"));
                        myObject.SetArea((float) Double.parseDouble(getElementText(itemElement, "area")));
                        myObject.SetnumberOfRooms(Integer.parseInt(getElementText(itemElement, "numberOfRooms")));
                        myObject.SetCreationDate(ZonedDateTime.parse(getElementText(itemElement, "creationDate")));

                        // Установка enum полей
                        myObject.Furnish(MyClass.Furnish.valueOf(getElementText(itemElement, "furnish")));
                        myObject.setView(MyClass.View.valueOf(getElementText(itemElement, "view")));
                        myObject.setTransport(MyClass.Transport.valueOf(getElementText(itemElement, "transport")));

                        // Установка Coordinates
                        Element coordinatesElement = (Element) itemElement.getElementsByTagName("coordinates").item(0);
                        if (coordinatesElement != null) {
                            Coordinates coordinates = new Coordinates();
                            coordinates.SetX(Double.parseDouble(getElementText(coordinatesElement, "x")));
                            coordinates.SetY(Float.parseFloat(getElementText(coordinatesElement, "y")));
                            myObject.SetCoordinates(coordinates);
                        }

                        // Установка House
                        Element houseElement = (Element) itemElement.getElementsByTagName("house").item(0);
                        if (houseElement != null) {
                            House house = new House();
                            house.SetYear(Integer.parseInt(getElementText(houseElement, "year")));
                            house.SetNumberOfFloors(Long.parseLong(getElementText(houseElement, "numberOfFloors")));
                            house.SetNumberOfFlatsOnFloor(Integer.parseInt(getElementText(houseElement, "numberOfFlatsOnFloor")));
                            house.SetNumberOfLifts(Long.parseLong(getElementText(houseElement, "numberOfLifts")));
                            myObject.setHouse(house);
                        }
                        //готовый объект добавляется в результирующую коллекцию
                        collection.add(myObject);
                    }
                }
            }

            System.out.println("Данные успешно загружены из файла: " + fileName);
            return collection;

        } catch (Exception e) {
            System.out.println("Ошибка загрузки XML: " + e.getMessage());
            return collection;
        }
    }

    // сохранение коллекции
    public void Save(LinkedHashSet<MyClass> collection, String fileName) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("data");
            doc.appendChild(root);

            Element lastIdElement = doc.createElement("lastId");
            lastIdElement.setTextContent(String.valueOf(MyClass.getlastId()));
            root.appendChild(lastIdElement);

            Element collectionElement = doc.createElement("collection");
            root.appendChild(collectionElement);

            for (MyClass item : collection) {
                Element itemElement = doc.createElement("item");
                // Добавляем поля объекта
                // Добавляем простые поля
                addElement(doc, itemElement, "id", String.valueOf(item.getId()));
                addElement(doc, itemElement, "name", item.getName());
                addElement(doc, itemElement, "area", String.valueOf(item.getArea()));
                addElement(doc, itemElement, "numberOfRooms", String.valueOf(item.getNumberOfRooms()));
                addElement(doc, itemElement, "creationDate", item.getCreationDate().toString());

                // Добавляем enum поля
                addElement(doc, itemElement, "furnish", item.getFurnish().name());
                addElement(doc, itemElement, "view", item.getView().name());
                addElement(doc, itemElement, "transport", item.getTransport().name());

                // Добавляем Coordinates
                if (item.getCoordinates() != null) {
                    Element coordinatesElement = doc.createElement("coordinates");
                    addElement(doc, coordinatesElement, "x", String.valueOf(item.getCoordinates().getX()));
                    addElement(doc, coordinatesElement, "y", String.valueOf(item.getCoordinates().getY()));
                    itemElement.appendChild(coordinatesElement);
                }

                // Добавляем House
                if (item.getHouse() != null) {
                    Element houseElement = doc.createElement("house");
                    addElement(doc, houseElement, "year", String.valueOf(item.getHouse().getYear()));
                    addElement(doc, houseElement, "numberOfFloors", String.valueOf(item.getHouse().getNumberOfFloors()));
                    addElement(doc, houseElement, "numberOfFlatsOnFloor", String.valueOf(item.getHouse().getNumberOfFlatsOnFloor()));
                    addElement(doc, houseElement, "numberOfLifts", String.valueOf(item.getHouse().getNumberOfLifts()));
                    itemElement.appendChild(houseElement);
                }

                collectionElement.appendChild(itemElement);
            }

            // Сохраняем в файл
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(new File(fileName));
            transformer.transform(source, result);

            System.out.println("Данные успешно сохранены в файл: " + fileName);

        } catch (Exception e) {
            System.out.println("Ошибка сохранения XML: " + e.getMessage());
        }
    }

    //добавляет элементы в xml документ
    private void addElement(Document doc, Element parent, String name, String value) {
        Element element = doc.createElement(name);
        element.setTextContent(value);
        parent.appendChild(element);
    }

    //получает текст из xml документа
    private String getElementText(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() > 0) {
            return nodes.item(0).getTextContent();
        }
        return "";
    }
}