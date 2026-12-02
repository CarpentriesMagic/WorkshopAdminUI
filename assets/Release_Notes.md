# 74.3
- Fix entries events.csv layout. :
  - All fields are now enclosed in quotes.
  - The date field is now in the format `dd/mm/yyyy`
  - The registration link should now be the pretix link with the slug that should lead directly to the registration page of the specific workshop.
  - Make sure you have the `.txt` files that are in the `descriptions` sub-directory. You can download them from the repository but they should also be included in assets.zip.
  - The files in the `descriptions` directory are included based on the `schedule` entry in the Workshops table, e.g. if the schedule is set to `python` then `descriptions/python.txt` is used for the description field of the events.csv file entry.
  - To create an event entry, highlight the workshop for which you want to create the entry and click the `Events` button. An entry will be added to the events.csv file. These entries can then be copied to the RSE website events.
